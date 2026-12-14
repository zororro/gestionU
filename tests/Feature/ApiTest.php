<?php

namespace Tests\Feature;

use App\Models\Etudiant;
use App\Models\Filiere;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Hash;
use Tests\TestCase;

class ApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_api_filieres_returns_json_list(): void
    {
        Filiere::create(['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel']);
        Filiere::create(['code' => 'GEST', 'nom' => 'Gestion', 'description' => 'Comptabilité']);

        $response = $this->getJson('/api/filieres');

        $response->assertStatus(200)
            ->assertJsonCount(2, 'data')
            ->assertJsonFragment(['code' => 'INFO', 'nom' => 'Informatique']);
    }

    public function test_api_register_login_and_logout_flow(): void
    {
        $badRegister = $this->postJson('/api/register', [
            'name' => '',
            'email' => 'invalide',
            'password' => '123',
            'password_confirmation' => '456',
        ]);
        $badRegister->assertStatus(422)
            ->assertJsonValidationErrors(['name', 'email', 'password']);

        $register = $this->postJson('/api/register', [
            'name' => 'Fatou Api',
            'email' => 'fatou.api@example.com',
            'password' => 'secret123',
            'password_confirmation' => 'secret123',
        ]);
        $register->assertStatus(201)
            ->assertJsonStructure(['message', 'user' => ['id', 'name', 'email'], 'token']);

        $badLogin = $this->postJson('/api/login', [
            'email' => 'fatou.api@example.com',
            'password' => 'faux',
        ]);
        $badLogin->assertStatus(401)
            ->assertJson(['message' => 'Adresse e-mail ou mot de passe incorrect.']);

        $login = $this->postJson('/api/login', [
            'email' => 'fatou.api@example.com',
            'password' => 'secret123',
        ]);
        $login->assertStatus(200)
            ->assertJsonStructure(['message', 'user', 'token']);

        $token = $login->json('token');

        $logout = $this->withHeader('Authorization', 'Bearer ' . $token)
            ->postJson('/api/logout');
        $logout->assertStatus(200)
            ->assertJson(['message' => 'Déconnexion réussie.']);
    }

    public function test_api_etudiants_routes_require_sanctum_and_support_search_and_details(): void
    {
        $info = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel']);
        $etu1 = Etudiant::create([
            'matricule' => 'ETU-2026-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'filiere_id' => $info->id,
        ]);
        Etudiant::create([
            'matricule' => 'ETU-2026-002',
            'nom' => 'Traoré',
            'prenom' => 'Moussa',
            'filiere_id' => $info->id,
        ]);

        // Non authentifié -> 401
        $this->getJson('/api/etudiants')->assertStatus(401);
        $this->getJson('/api/etudiants/' . $etu1->id)->assertStatus(401);

        $user = User::create([
            'name' => 'Mobile User',
            'email' => 'mobile@example.com',
            'password' => Hash::make('password123'),
        ]);
        $token = $user->createToken('test-token')->plainTextToken;

        // Liste complète
        $this->withHeader('Authorization', 'Bearer ' . $token)
            ->getJson('/api/etudiants')
            ->assertStatus(200)
            ->assertJsonCount(2, 'data');

        // Recherche par ?q=
        $this->withHeader('Authorization', 'Bearer ' . $token)
            ->getJson('/api/etudiants?q=Diallo')
            ->assertStatus(200)
            ->assertJsonCount(1, 'data')
            ->assertJsonFragment(['matricule' => 'ETU-2026-001', 'nom' => 'Diallo']);

        // Détails d'un étudiant avec sa filière
        $this->withHeader('Authorization', 'Bearer ' . $token)
            ->getJson('/api/etudiants/' . $etu1->id)
            ->assertStatus(200)
            ->assertJsonPath('data.matricule', 'ETU-2026-001')
            ->assertJsonPath('data.filiere.code', 'INFO');

        // Étudiant introuvable -> 404 JSON
        $this->withHeader('Authorization', 'Bearer ' . $token)
            ->getJson('/api/etudiants/99999')
            ->assertStatus(404)
            ->assertJson(['message' => 'Étudiant introuvable.']);
    }
}
