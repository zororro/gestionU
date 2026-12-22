<?php

namespace Tests\Feature;

use App\Models\Cours;
use App\Models\Enseignant;
use App\Models\Etudiant;
use App\Models\Filiere;
use App\Models\User;
use Database\Seeders\UserSeeder;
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
            ->assertJsonPath('endpoints.stats', '/api/stats')
            ->assertJsonPath('endpoints.enseignants', '/api/enseignants')
            ->assertJsonPath('endpoints.cours', '/api/cours');
    }

    public function test_api_routes_always_return_json_even_without_accept_header(): void
    {
        $this->get('/api/etudiants')
            ->assertStatus(401)
            ->assertHeader('content-type', 'application/json')
            ->assertJsonStructure(['message']);

        $this->get('/api/route-inexistante')
            ->assertStatus(404)
            ->assertHeader('content-type', 'application/json')
            ->assertJsonStructure(['message']);

        $this->post('/api/login', [])
            ->assertStatus(422)
            ->assertHeader('content-type', 'application/json')
            ->assertJsonValidationErrors(['email', 'password']);
    }

    public function test_api_filieres_full_crud_and_conflict_handling(): void
    {
        $info = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel']);
        $gest = Filiere::create(['code' => 'GEST', 'nom' => 'Gestion', 'description' => 'Comptabilité']);

        $this->getJson('/api/filieres')
            ->assertUnauthorized();
        $this->postJson('/api/filieres', ['code' => 'MATH', 'nom' => 'Mathématiques'])
            ->assertUnauthorized();

        $user = User::factory()->create();

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/filieres')
            ->assertOk()
            ->assertJsonCount(2, 'data')
            ->assertJsonFragment(['code' => 'INFO', 'nom' => 'Informatique']);

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/filieres/'.$info->id)
            ->assertOk()
            ->assertJsonPath('data.code', 'INFO');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/filieres/99999')
            ->assertNotFound()
            ->assertJson(['message' => 'Filière introuvable.']);

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/filieres/invalide')
            ->assertNotFound()
            ->assertJson(['message' => 'Filière introuvable.']);

        // Validation 422
        $this->actingAs($user, 'sanctum')
            ->postJson('/api/filieres', ['code' => 'INFO', 'nom' => ''])
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['code', 'nom']);

        // Création 201
        $created = $this->actingAs($user, 'sanctum')
            ->postJson('/api/filieres', [
                'code' => 'MATH',
                'nom' => 'Mathématiques',
                'description' => 'Algèbre et analyse',
            ]);
        $created->assertCreated()
            ->assertJsonPath('data.code', 'MATH');

        $mathId = $created->json('data.id');

        // Mise à jour 200
        $this->actingAs($user, 'sanctum')
            ->putJson('/api/filieres/'.$mathId, [
                'code' => 'MATH-APPL',
                'nom' => 'Mathématiques Appliquées',
                'description' => 'Statistiques',
            ])
            ->assertOk()
            ->assertJsonPath('data.code', 'MATH-APPL');

        // Suppression impossible (409) si des étudiants sont liés
        Etudiant::factory()->create(['filiere_id' => $info->id]);
        $this->actingAs($user, 'sanctum')
            ->deleteJson('/api/filieres/'.$info->id)
            ->assertStatus(409)
            ->assertJsonStructure(['message']);
        $this->assertDatabaseHas('filieres', ['id' => $info->id]);

        // Suppression impossible (409) si des cours sont liés
        $enseignant = Enseignant::factory()->create();
        Cours::factory()->create(['filiere_id' => $gest->id, 'enseignant_id' => $enseignant->id]);
        $this->actingAs($user, 'sanctum')
            ->deleteJson('/api/filieres/'.$gest->id)
            ->assertStatus(409);
        $this->assertDatabaseHas('filieres', ['id' => $gest->id]);

        // Suppression réussie 204 si aucun enregistrement lié
        $this->actingAs($user, 'sanctum')
            ->deleteJson('/api/filieres/'.$mathId)
            ->assertNoContent();
        $this->assertDatabaseMissing('filieres', ['id' => $mathId]);
    }

    public function test_api_stats_are_public_and_include_total_counts(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Etudiant::create([
            'matricule' => 'ETU-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'email' => 'aminata.diallo@gestionu.edu',
            'filiere_id' => $filiere->id,
        ]);

        $this->getJson('/api/stats')
            ->assertOk()
            ->assertExactJson(['data' => ['etudiants' => 1, 'filieres' => 1]]);
    }

    public function test_user_seeder_creates_one_test_account_with_a_hashed_password(): void
    {
        $this->seed(UserSeeder::class);

        $user = User::where('email', 'test@example.com')->firstOrFail();
        $this->assertTrue(Hash::check('password', $user->password));

        $this->seed(UserSeeder::class);
        $this->assertDatabaseCount('users', 1);
    }

    public function test_api_etudiants_support_pagination_and_latest_order(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $ancien = Etudiant::create([
            'matricule' => 'ETU-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'email' => 'aminata.diallo@gestionu.edu',
            'filiere_id' => $filiere->id,
            'created_at' => now()->subDay(),
        ]);
        Etudiant::create([
            'matricule' => 'ETU-002',
            'nom' => 'Traoré',
            'prenom' => 'Moussa',
            'email' => 'moussa.traore@gestionu.edu',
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

    public function test_api_can_create_update_and_delete_students_for_authenticated_users(): void
    {
        Storage::fake('public');
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $autreFiliere = Filiere::create(['code' => 'GEST', 'nom' => 'Gestion']);
        $user = User::factory()->create();
        $token = $user->createToken('test-token')->plainTextToken;

        $this->postJson('/api/etudiants', [
            'matricule' => 'ETU-API-001',
            'nom' => 'Sow',
            'prenom' => 'Mariama',
            'email' => 'mariama.sow@gestionu.edu',
            'filiere_id' => $filiere->id,
        ])
            ->assertUnauthorized();

        $create = $this->withHeader('Authorization', 'Bearer '.$token)
            ->postJson('/api/etudiants', [
                'matricule' => 'ETU-API-001',
                'nom' => 'Sow',
                'prenom' => 'Mariama',
                'email' => 'mariama.sow@gestionu.edu',
                'telephone' => '+223 70 12 34 56',
                'date_naissance' => '2003-05-14',
                'filiere_id' => $filiere->id,
            ]);

        $create->assertCreated()
            ->assertJsonPath('data.matricule', 'ETU-API-001')
            ->assertJsonPath('data.email', 'mariama.sow@gestionu.edu')
            ->assertJsonPath('data.telephone', '+223 70 12 34 56')
            ->assertJsonPath('data.date_naissance', '2003-05-14')
            ->assertJsonPath('data.filiere.code', 'INFO');

        $etudiantId = $create->json('data.id');
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->putJson('/api/etudiants/'.$etudiantId, [
                'matricule' => 'ETU-API-002',
                'nom' => 'Sow',
                'prenom' => 'Mariama',
                'email' => 'mariama.updated@gestionu.edu',
                'telephone' => '+223 76 00 00 00',
                'date_naissance' => '2003-05-15',
                'filiere_id' => $autreFiliere->id,
            ])
            ->assertOk()
            ->assertJsonPath('data.matricule', 'ETU-API-002')
            ->assertJsonPath('data.email', 'mariama.updated@gestionu.edu')
            ->assertJsonPath('data.filiere.code', 'GEST');

        $this->assertDatabaseHas('etudiants', [
            'id' => $etudiantId,
            'matricule' => 'ETU-API-002',
            'email' => 'mariama.updated@gestionu.edu',
            'filiere_id' => $autreFiliere->id,
        ]);

        // Suppression 204 (et 404 ensuite)
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->deleteJson('/api/etudiants/'.$etudiantId)
            ->assertNoContent();
        $this->assertDatabaseMissing('etudiants', ['id' => $etudiantId]);

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->deleteJson('/api/etudiants/'.$etudiantId)
            ->assertNotFound()
            ->assertJson(['message' => 'Étudiant introuvable.']);
    }

    public function test_api_rejects_duplicate_matricule_email_and_invalid_filiere(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Etudiant::create([
            'matricule' => 'ETU-EXISTANT',
            'nom' => 'Diallo',
            'prenom' => 'Awa',
            'email' => 'awa.existant@gestionu.edu',
            'filiere_id' => $filiere->id,
        ]);
        $user = User::factory()->create();
        $token = $user->createToken('test-token')->plainTextToken;

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->postJson('/api/etudiants', [
                'matricule' => 'ETU-EXISTANT',
                'nom' => '',
                'prenom' => '',
                'email' => 'awa.existant@gestionu.edu',
                'date_naissance' => 'date-invalide',
                'filiere_id' => 99999,
            ])
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['matricule', 'nom', 'prenom', 'email', 'date_naissance', 'filiere_id'])
            ->assertJsonPath('errors.matricule.0', 'Ce matricule est déjà utilisé.')
            ->assertJsonPath('errors.email.0', 'Cette adresse e-mail est déjà utilisée.')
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
            'email' => 'awa.photo@gestionu.edu',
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
            'email' => 'ibrahim.photo@gestionu.edu',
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

        $this->getJson('/api/user')
            ->assertUnauthorized();
        $this->getJson('/api/user_list')
            ->assertUnauthorized();

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/user')
            ->assertOk()
            ->assertJsonPath('email', 'fatou.api@example.com');

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/user_list')
            ->assertOk()
            ->assertJsonFragment([
                'email' => 'fatou.api@example.com',
                'name' => 'Fatou Api',
            ]);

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
            'email' => 'aminata.diallo@gestionu.edu',
            'filiere_id' => $info->id,
        ]);
        Etudiant::create([
            'matricule' => 'ETU-2026-002',
            'nom' => 'Traoré',
            'prenom' => 'Moussa',
            'email' => 'moussa.traore@gestionu.edu',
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

        // Recherche par ?q= (nom et e-mail)
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants?q=Diallo')
            ->assertStatus(200)
            ->assertJsonCount(1, 'data')
            ->assertJsonFragment(['matricule' => 'ETU-2026-001', 'nom' => 'Diallo']);

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants?q=moussa.traore@gestionu.edu')
            ->assertStatus(200)
            ->assertJsonCount(1, 'data')
            ->assertJsonFragment(['matricule' => 'ETU-2026-002', 'nom' => 'Traoré']);

        // Détails d'un étudiant avec sa filière
        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/etudiants/'.$etu1->id)
            ->assertStatus(200)
            ->assertJsonPath('data.matricule', 'ETU-2026-001')
            ->assertJsonPath('data.email', 'aminata.diallo@gestionu.edu')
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

    public function test_api_enseignants_full_crud_validation_and_conflict(): void
    {
        $this->getJson('/api/enseignants')->assertUnauthorized();

        $user = User::factory()->create();
        $enseignant = Enseignant::create([
            'nom' => 'Camara',
            'prenom' => 'Moussa',
            'email' => 'moussa.camara@gestionu.edu',
            'specialite' => 'API REST',
            'telephone' => '+223 66 00 0101',
        ]);

        // Liste & détails
        $this->actingAs($user, 'sanctum')
            ->getJson('/api/enseignants')
            ->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.email', 'moussa.camara@gestionu.edu');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/enseignants/'.$enseignant->id)
            ->assertOk()
            ->assertJsonPath('data.specialite', 'API REST');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/enseignants/99999')
            ->assertNotFound()
            ->assertJson(['message' => 'Enseignant introuvable.']);

        // Validation 422
        $this->actingAs($user, 'sanctum')
            ->postJson('/api/enseignants', [
                'nom' => '',
                'prenom' => '',
                'email' => 'moussa.camara@gestionu.edu',
                'specialite' => '',
            ])
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['nom', 'prenom', 'email', 'specialite']);

        // Création 201
        $created = $this->actingAs($user, 'sanctum')
            ->postJson('/api/enseignants', [
                'nom' => 'Sidibé',
                'prenom' => 'Kadiatou',
                'email' => 'kadiatou.sidibe@gestionu.edu',
                'specialite' => 'Bases de données',
                'telephone' => '+223 66 00 0102',
            ]);
        $created->assertCreated()
            ->assertJsonPath('data.nom', 'Sidibé');

        $newId = $created->json('data.id');

        // Mise à jour 200 (en conservant son propre email)
        $this->actingAs($user, 'sanctum')
            ->putJson('/api/enseignants/'.$newId, [
                'nom' => 'Sidibé',
                'prenom' => 'Kadiatou',
                'email' => 'kadiatou.sidibe@gestionu.edu',
                'specialite' => 'Architecture SQL',
                'telephone' => '+223 66 00 0199',
            ])
            ->assertOk()
            ->assertJsonPath('data.specialite', 'Architecture SQL');

        // Conflit 409 si lié à un cours
        $filiere = Filiere::factory()->create();
        Cours::factory()->create([
            'filiere_id' => $filiere->id,
            'enseignant_id' => $enseignant->id,
        ]);
        $this->actingAs($user, 'sanctum')
            ->deleteJson('/api/enseignants/'.$enseignant->id)
            ->assertStatus(409)
            ->assertJsonStructure(['message']);
        $this->assertDatabaseHas('enseignants', ['id' => $enseignant->id]);

        // Suppression 204 sans cours lié
        $this->actingAs($user, 'sanctum')
            ->deleteJson('/api/enseignants/'.$newId)
            ->assertNoContent();
        $this->assertDatabaseMissing('enseignants', ['id' => $newId]);
    }

    public function test_api_cours_full_crud_filtering_and_validation(): void
    {
        $this->getJson('/api/cours')->assertUnauthorized();

        $user = User::factory()->create();
        $info = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $gest = Filiere::create(['code' => 'GEST', 'nom' => 'Gestion']);
        $camara = Enseignant::factory()->create(['nom' => 'Camara']);
        $sidibe = Enseignant::factory()->create(['nom' => 'Sidibé']);

        $coursInfo = Cours::create([
            'code' => 'INFO-301',
            'intitule' => 'API REST',
            'description' => 'Laravel Sanctum',
            'volume_horaire' => 45,
            'filiere_id' => $info->id,
            'enseignant_id' => $camara->id,
        ]);
        Cours::create([
            'code' => 'GEST-101',
            'intitule' => 'Comptabilité',
            'volume_horaire' => 30,
            'filiere_id' => $gest->id,
            'enseignant_id' => $sidibe->id,
        ]);

        // Liste complète + filtrage ?filiere_id= et ?enseignant_id=
        $this->actingAs($user, 'sanctum')
            ->getJson('/api/cours')
            ->assertOk()
            ->assertJsonCount(2, 'data');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/cours?filiere_id='.$info->id)
            ->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.code', 'INFO-301');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/cours?enseignant_id='.$sidibe->id)
            ->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.code', 'GEST-101');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/cours?filiere_id=invalide')
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['filiere_id']);

        // Détails 200 et 404
        $this->actingAs($user, 'sanctum')
            ->getJson('/api/cours/'.$coursInfo->id)
            ->assertOk()
            ->assertJsonPath('data.filiere.code', 'INFO')
            ->assertJsonPath('data.enseignant.nom', 'Camara');

        $this->actingAs($user, 'sanctum')
            ->getJson('/api/cours/99999')
            ->assertNotFound()
            ->assertJson(['message' => 'Cours introuvable.']);

        // Validation 422
        $this->actingAs($user, 'sanctum')
            ->postJson('/api/cours', [
                'code' => 'INFO-301',
                'intitule' => '',
                'volume_horaire' => 0,
                'filiere_id' => 99999,
                'enseignant_id' => 99999,
            ])
            ->assertUnprocessable()
            ->assertJsonValidationErrors(['code', 'intitule', 'volume_horaire', 'filiere_id', 'enseignant_id']);

        // Création 201
        $created = $this->actingAs($user, 'sanctum')
            ->postJson('/api/cours', [
                'code' => 'INFO-402',
                'intitule' => 'Développement Mobile Android',
                'description' => 'Consommation API JSON',
                'volume_horaire' => 40,
                'filiere_id' => $info->id,
                'enseignant_id' => $camara->id,
            ]);
        $created->assertCreated()
            ->assertJsonPath('data.code', 'INFO-402')
            ->assertJsonPath('data.filiere.code', 'INFO');

        $coursId = $created->json('data.id');

        // Mise à jour 200
        $this->actingAs($user, 'sanctum')
            ->putJson('/api/cours/'.$coursId, [
                'code' => 'INFO-402',
                'intitule' => 'Android Avancé',
                'description' => 'Java + REST',
                'volume_horaire' => 50,
                'filiere_id' => $info->id,
                'enseignant_id' => $sidibe->id,
            ])
            ->assertOk()
            ->assertJsonPath('data.intitule', 'Android Avancé')
            ->assertJsonPath('data.volume_horaire', 50)
            ->assertJsonPath('data.enseignant.nom', 'Sidibé');

        // Suppression 204
        $this->actingAs($user, 'sanctum')
            ->deleteJson('/api/cours/'.$coursId)
            ->assertNoContent();
        $this->assertDatabaseMissing('cours', ['id' => $coursId]);
    }
}
