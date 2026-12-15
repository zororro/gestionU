<?php

namespace Tests\Feature;

use App\Models\Etudiant;
use App\Models\Filiere;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

class ApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_api_root_lists_available_endpoints(): void
    {
        $this->getJson('/api')
            ->assertOk()
            ->assertJsonPath('endpoints.stats', '/api/stats');
    }

    public function test_api_filieres_returns_json_list(): void
    {
        Filiere::create(['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel']);
        Filiere::create(['code' => 'GEST', 'nom' => 'Gestion', 'description' => 'Comptabilité']);

        $response = $this->getJson('/api/filieres');

        $response->assertStatus(200)
            ->assertJsonCount(2, 'data')
            ->assertJsonFragment(['code' => 'INFO', 'nom' => 'Informatique']);
    }

    public function test_api_stats_are_public_and_include_total_counts(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Etudiant::create([
            'matricule' => 'ETU-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'filiere_id' => $filiere->id,
        ]);

        $this->getJson('/api/stats')
            ->assertOk()
            ->assertExactJson(['data' => ['etudiants' => 1, 'filieres' => 1]]);
    }

    public function test_api_etudiants_support_pagination_and_latest_order(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $ancien = Etudiant::create([
            'matricule' => 'ETU-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'filiere_id' => $filiere->id,
            'created_at' => now()->subDay(),
        ]);
        Etudiant::create([
            'matricule' => 'ETU-002',
            'nom' => 'Traoré',
            'prenom' => 'Moussa',
            'filiere_id' => $filiere->id,
        ]);
        $user = User::factory()->create();

        $response = $this->actingAs($user, 'sanctum')
            ->getJson('/api/etudiants?per_page=1&page=2&sort=latest');

        $response->assertOk()
            ->assertJsonPath('meta.current_page', 2)
            ->assertJsonPath('meta.per_page', 1)
            ->assertJsonPath('meta.total', 2)
            ->assertJsonPath('data.0.id', $ancien->id);
    }

    public function test_api_etudiants_return_french_validation_errors_for_invalid_pagination(): void
    {
        $user = User::factory()->create();

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/etudiants?per_page=101')
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['per_page'])
            ->assertJsonPath('errors.per_page.0', 'Le nombre de résultats par page ne peut pas dépasser 100.');
    }

    public function test_api_can_create_and_update_students_for_authenticated_users(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $autreFiliere = Filiere::create(['code' => 'GEST', 'nom' => 'Gestion']);
        $user = User::factory()->create();
        $token = $user->createToken('test-token')->plainTextToken;

        $this->postJson('/api/etudiants', [
            'matricule' => 'ETU-API-001',
            'nom' => 'Sow',
            'prenom' => 'Mariama',
            'filiere_id' => $filiere->id,
        ])
            ->assertUnauthorized();

        $create = $this->withHeader('Authorization', 'Bearer '.$token)
            ->postJson('/api/etudiants', [
                'matricule' => 'ETU-API-001',
                'nom' => 'Sow',
                'prenom' => 'Mariama',
                'filiere_id' => $filiere->id,
            ]);

        $create->assertCreated()
            ->assertJsonPath('data.matricule', 'ETU-API-001')
            ->assertJsonPath('data.filiere.code', 'INFO');

        $etudiantId = $create->json('data.id');
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->putJson('/api/etudiants/'.$etudiantId, [
                'matricule' => 'ETU-API-002',
                'nom' => 'Sow',
                'prenom' => 'Mariama',
                'filiere_id' => $autreFiliere->id,
            ])
            ->assertOk()
            ->assertJsonPath('data.matricule', 'ETU-API-002')
            ->assertJsonPath('data.filiere.code', 'GEST');

        $this->assertDatabaseHas('etudiants', [
            'id' => $etudiantId,
            'matricule' => 'ETU-API-002',
            'filiere_id' => $autreFiliere->id,
        ]);
    }

    public function test_api_rejects_duplicate_matricule_and_invalid_filiere(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Etudiant::create([
            'matricule' => 'ETU-EXISTANT',
            'nom' => 'Diallo',
            'prenom' => 'Awa',
            'filiere_id' => $filiere->id,
        ]);
        $user = User::factory()->create();
        $token = $user->createToken('test-token')->plainTextToken;

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->postJson('/api/etudiants', [
                'matricule' => 'ETU-EXISTANT',
                'nom' => '',
                'prenom' => '',
                'filiere_id' => 99999,
            ])
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['matricule', 'nom', 'prenom', 'filiere_id'])
            ->assertJsonPath('errors.matricule.0', 'Ce matricule est déjà utilisé.')
            ->assertJsonPath('errors.filiere_id.0', 'La filière sélectionnée est introuvable.');
    }

    public function test_api_upload_photo_requires_image_and_returns_photo_url(): void
    {
        config(['app.url' => 'http://10.0.2.2:8000']);
        Storage::fake('public');
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $etudiant = Etudiant::create([
            'matricule' => 'ETU-PHOTO',
            'nom' => 'Diallo',
            'prenom' => 'Awa',
            'filiere_id' => $filiere->id,
        ]);
        $user = User::factory()->create();
        $token = $user->createToken('test-token')->plainTextToken;

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->postJson('/api/etudiants/'.$etudiant->id.'/photo', [])
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['photo'])
            ->assertJsonPath('errors.photo.0', 'La photo est obligatoire.');

        $response = $this->withHeader('Authorization', 'Bearer '.$token)
            ->withHeader('Host', '10.0.2.2:8000')
            ->withServerVariables([
                'HTTP_HOST' => '10.0.2.2:8000',
                'SERVER_NAME' => '10.0.2.2',
                'SERVER_PORT' => '8000',
            ])
            ->post('/api/etudiants/'.$etudiant->id.'/photo', [
                'photo' => UploadedFile::fake()->createWithContent(
                    'identite.png',
                    base64_decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=')
                )->mimeType('image/png'),
            ]);

        $response->assertOk()
            ->assertJsonPath('message', 'Photo envoyée avec succès.')
            ->assertJsonStructure(['data' => ['photo_url']]);

        $etudiant->refresh();
        $this->assertNotNull($etudiant->photo);
        Storage::disk('public')->assertExists($etudiant->photo);
        $this->assertStringStartsWith(
            'http://10.0.2.2:8000/storage/photos/',
            $response->json('data.photo_url')
        );
    }

    public function test_api_photo_upload_replaces_and_deletes_previous_photo(): void
    {
        Storage::fake('public');
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Storage::disk('public')->put('photos/ancienne.jpg', 'ancienne-image');
        $etudiant = Etudiant::create([
            'matricule' => 'ETU-PHOTO-OLD',
            'nom' => 'Keita',
            'prenom' => 'Ibrahim',
            'filiere_id' => $filiere->id,
            'photo' => 'photos/ancienne.jpg',
        ]);
        $user = User::factory()->create();
        $token = $user->createToken('test-token')->plainTextToken;

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->post('/api/etudiants/'.$etudiant->id.'/photo', [
                'photo' => UploadedFile::fake()->createWithContent(
                    'nouvelle.png',
                    base64_decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=')
                )->mimeType('image/png'),
            ])
            ->assertOk();

        Storage::disk('public')->assertMissing('photos/ancienne.jpg');
        $etudiant->refresh();
        Storage::disk('public')->assertExists($etudiant->photo);
        $this->assertNotSame('photos/ancienne.jpg', $etudiant->photo);
    }

    public function test_api_register_login_and_logout_flow(): void
    {
        $badRegister = $this->postJson('/api/register', [
            'name' => '',
            'email' => 'invalide',
            'password' => 'secret123',
            'password_confirmation' => 'secret456',
        ]);
        $badRegister->assertStatus(422)
            ->assertJsonValidationErrors(['name', 'email', 'password']);
        $badRegister->assertJsonPath(
            'errors.password.0',
            'La confirmation du mot de passe ne correspond pas.'
        );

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

        $logout = $this->withHeader('Authorization', 'Bearer '.$token)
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
        $this->getJson('/api/etudiants/'.$etu1->id)->assertStatus(401);

        $user = User::create([
            'name' => 'Mobile User',
            'email' => 'mobile@example.com',
            'password' => Hash::make('password123'),
        ]);
        $token = $user->createToken('test-token')->plainTextToken;

        // Liste complète
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants')
            ->assertStatus(200)
            ->assertJsonCount(2, 'data');

        // Recherche par ?q=
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants?q=Diallo')
            ->assertStatus(200)
            ->assertJsonCount(1, 'data')
            ->assertJsonFragment(['matricule' => 'ETU-2026-001', 'nom' => 'Diallo']);

        // Détails d'un étudiant avec sa filière
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants/'.$etu1->id)
            ->assertStatus(200)
            ->assertJsonPath('data.matricule', 'ETU-2026-001')
            ->assertJsonPath('data.filiere.code', 'INFO');

        // Étudiant introuvable -> 404 JSON
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants/99999')
            ->assertStatus(404)
            ->assertJson(['message' => 'Étudiant introuvable.']);

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants/invalide')
            ->assertNotFound()
            ->assertJson(['message' => 'Étudiant introuvable.']);
    }
}
