<?php

namespace Tests\Feature;

use App\Models\Cours;
use App\Models\Enseignant;
use App\Models\Etudiant;
use App\Models\Filiere;
use App\Models\User;
use Database\Seeders\DatabaseSeeder;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

class GestionUTest extends TestCase
{
    use RefreshDatabase;

    public function test_home_and_filieres_pages_load_with_shared_layout_and_css(): void
    {
        $filiere = Filiere::create([
            'code' => 'INFO',
            'nom' => 'Informatique',
            'description' => 'Génie logiciel',
        ]);

        $homeResponse = $this->get('/');
        $homeResponse->assertStatus(200);
        $homeResponse->assertSee('Accueil');
        $homeResponse->assertSee('Connexion');
        $homeResponse->assertSee('Inscription');
        $homeResponse->assertSee('Recherche');
        $homeResponse->assertSee('css/style.css');
        $homeResponse->assertSee('Afficher le menu');
        $homeResponse->assertSee('Chiffres clés');

        $filieresResponse = $this->get('/filieres');
        $filieresResponse->assertStatus(200);
        $filieresResponse->assertSee('Informatique');
        $filieresResponse->assertSee('INFO');
        $filieresResponse->assertSee('0 étudiant');
        $filieresResponse->assertSee('css/style.css');

        $this->get('/filieres/'.$filiere->id)
            ->assertStatus(200)
            ->assertSee('Informatique');
    }

    public function test_home_shows_recent_students_only_to_authenticated_users(): void
    {
        $user = User::factory()->create();
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Etudiant::create([
            'matricule' => 'ETU-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'filiere_id' => $filiere->id,
        ]);

        $this->get('/')
            ->assertOk()
            ->assertDontSee('Aminata Diallo')
            ->assertSee('1');

        $this->actingAs($user)
            ->get('/')
            ->assertOk()
            ->assertSee('Étudiants récemment ajoutés')
            ->assertSee('Aminata Diallo')
            ->assertSee('ETU-001')
            ->assertSee('Informatique');
    }

    public function test_user_can_register_with_hashed_password_and_validation(): void
    {
        $badResponse = $this->post('/inscription', [
            'name' => '',
            'email' => 'not-an-email',
            'password' => '123',
            'password_confirmation' => '456',
        ]);
        $badResponse->assertSessionHasErrors(['name', 'email', 'password']);

        $response = $this->post('/inscription', [
            'name' => 'Awa Diallo',
            'email' => 'awa@example.com',
            'password' => 'secret123',
            'password_confirmation' => 'secret123',
        ]);

        $response->assertRedirect('/etudiants');
        $this->assertAuthenticated();

        $user = User::where('email', 'awa@example.com')->first();
        $this->assertNotNull($user);
        $this->assertNotSame('secret123', $user->password);
        $this->assertTrue(Hash::check('secret123', $user->password));
    }

    public function test_user_can_login_and_logout(): void
    {
        User::create([
            'name' => 'Moussa',
            'email' => 'moussa@example.com',
            'password' => Hash::make('motdepasse'),
        ]);

        $this->post('/connexion', [
            'email' => 'moussa@example.com',
            'password' => 'mauvais',
        ])->assertSessionHasErrors('email');
        $this->assertGuest();

        $this->post('/connexion', [
            'email' => 'moussa@example.com',
            'password' => 'motdepasse',
        ])->assertRedirect('/etudiants');
        $this->assertAuthenticated();

        $this->post('/deconnexion')->assertRedirect('/');
        $this->assertGuest();
    }

    public function test_students_list_and_details_require_authentication(): void
    {
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $etudiant = Etudiant::create([
            'matricule' => 'ETU-001',
            'nom' => 'Traoré',
            'prenom' => 'Moussa',
            'filiere_id' => $filiere->id,
        ]);

        $this->get('/etudiants')->assertRedirect('/connexion');
        $this->get('/etudiants/'.$etudiant->id)->assertRedirect('/connexion');
    }

    public function test_authenticated_user_can_search_students_and_view_details(): void
    {
        $user = User::factory()->create();
        $info = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel']);
        $gest = Filiere::create(['code' => 'GEST', 'nom' => 'Gestion']);

        $etu1 = Etudiant::create([
            'matricule' => 'ETU-2026-001',
            'nom' => 'Diallo',
            'prenom' => 'Aminata',
            'email' => 'aminata.diallo@gestionu.edu',
            'telephone' => '+223 70 00 0001',
            'date_naissance' => '2003-04-12',
            'filiere_id' => $info->id,
        ]);
        Etudiant::create([
            'matricule' => 'ETU-2026-002',
            'nom' => 'Coulibaly',
            'prenom' => 'Bakary',
            'email' => 'bakary.coulibaly@gestionu.edu',
            'filiere_id' => $gest->id,
        ]);

        $this->actingAs($user)
            ->get('/etudiants')
            ->assertStatus(200)
            ->assertSee('Diallo')
            ->assertSee('Coulibaly');

        // Recherche par nom
        $this->actingAs($user)
            ->get('/etudiants?q=Diallo')
            ->assertStatus(200)
            ->assertSee('Aminata')
            ->assertDontSee('Coulibaly');

        // Recherche par prénom
        $this->actingAs($user)
            ->get('/etudiants?q=Bakary')
            ->assertStatus(200)
            ->assertSee('Coulibaly')
            ->assertDontSee('Diallo');

        // Recherche par matricule
        $this->actingAs($user)
            ->get('/etudiants?q=2026-001')
            ->assertStatus(200)
            ->assertSee('Diallo')
            ->assertDontSee('Coulibaly');

        // Recherche par e-mail
        $this->actingAs($user)
            ->get('/etudiants?q=aminata.diallo@gestionu.edu')
            ->assertStatus(200)
            ->assertSee('Diallo')
            ->assertDontSee('Coulibaly');

        // Détails d'un étudiant
        $this->actingAs($user)
            ->get('/etudiants/'.$etu1->id)
            ->assertStatus(200)
            ->assertSee('ETU-2026-001')
            ->assertSee('Diallo')
            ->assertSee('Aminata')
            ->assertSee('aminata.diallo@gestionu.edu')
            ->assertSee('+223 70 00 0001')
            ->assertSee('Informatique');
    }

    public function test_authenticated_user_can_create_and_modify_a_student(): void
    {
        $user = User::factory()->create();
        $info = Filiere::create([
            'code' => 'INFO',
            'nom' => 'Informatique',
            'description' => 'Génie logiciel',
        ]);
        $gest = Filiere::create([
            'code' => 'GEST',
            'nom' => 'Gestion',
        ]);

        $this->actingAs($user)
            ->get('/etudiants/create')
            ->assertOk()
            ->assertSee('Ajouter un étudiant');

        $this->actingAs($user)
            ->post('/etudiants', [
                'matricule' => 'ETU-NOUVEAU',
                'nom' => 'Sow',
                'prenom' => 'Mariama',
                'email' => 'mariama.sow@gestionu.edu',
                'telephone' => '+223 70 11 22 33',
                'date_naissance' => '2003-05-10',
                'filiere_id' => $info->id,
            ])
            ->assertRedirect();

        $etudiant = Etudiant::where('matricule', 'ETU-NOUVEAU')->firstOrFail();
        $this->assertSame('Sow', $etudiant->nom);
        $this->assertSame('mariama.sow@gestionu.edu', $etudiant->email);

        $this->actingAs($user)
            ->get('/etudiants/'.$etudiant->id.'/edit')
            ->assertOk()
            ->assertSee('Modifier un étudiant')
            ->assertSee('ETU-NOUVEAU')
            ->assertSee('mariama.sow@gestionu.edu');

        $this->actingAs($user)
            ->put('/etudiants/'.$etudiant->id, [
                'matricule' => 'ETU-MODIFIE',
                'nom' => 'Sow',
                'prenom' => 'Mariama',
                'email' => 'mariama.modifiee@gestionu.edu',
                'telephone' => '+223 70 99 88 77',
                'date_naissance' => '2003-05-11',
                'filiere_id' => $gest->id,
            ])
            ->assertRedirect('/etudiants/'.$etudiant->id);

        $etudiant->refresh();
        $this->assertSame('ETU-MODIFIE', $etudiant->matricule);
        $this->assertSame('mariama.modifiee@gestionu.edu', $etudiant->email);
        $this->assertSame($gest->id, $etudiant->filiere_id);
    }

    public function test_student_creation_rejects_duplicate_matricule_and_missing_filiere(): void
    {
        $user = User::factory()->create();
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        Etudiant::create([
            'matricule' => 'ETU-EXISTANT',
            'nom' => 'Diallo',
            'prenom' => 'Awa',
            'filiere_id' => $filiere->id,
        ]);

        $this->actingAs($user)
            ->from('/etudiants/create')
            ->post('/etudiants', [
                'matricule' => 'ETU-EXISTANT',
                'nom' => '',
                'prenom' => '',
                'filiere_id' => 99999,
            ])
            ->assertRedirect('/etudiants/create')
            ->assertSessionHasErrors([
                'matricule',
                'nom',
                'prenom',
                'filiere_id',
            ]);
    }

    public function test_authenticated_user_can_upload_and_replace_a_student_photo(): void
    {
        Storage::fake('public');
        $user = User::factory()->create();
        $filiere = Filiere::create(['code' => 'INFO', 'nom' => 'Informatique']);
        $etudiant = Etudiant::create([
            'matricule' => 'ETU-WEB-PHOTO',
            'nom' => 'Diallo',
            'prenom' => 'Awa',
            'filiere_id' => $filiere->id,
        ]);

        $this->actingAs($user)
            ->post('/etudiants/'.$etudiant->id.'/photo', [
                'photo' => UploadedFile::fake()->createWithContent(
                    'identite.png',
                    base64_decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=')
                )->mimeType('image/png'),
            ])
            ->assertRedirect('/etudiants/'.$etudiant->id)
            ->assertSessionHas('success', 'Photo envoyée avec succès.');

        $etudiant->refresh();
        $this->assertNotNull($etudiant->photo);
        Storage::disk('public')->assertExists($etudiant->photo);

        $this->actingAs($user)
            ->get('/etudiants/'.$etudiant->id)
            ->assertOk()
            ->assertSee('storage/'.$etudiant->photo, false);
    }

    public function test_seeders_run_without_duplicates(): void
    {
        $this->seed(DatabaseSeeder::class);
        $this->seed(DatabaseSeeder::class);

        $this->assertSame(3, Filiere::count());
        $this->assertSame(245, Etudiant::count());
        $this->assertSame(4, Enseignant::count());
        $this->assertSame(4, Cours::count());
        $this->assertSame(1, User::where('email', 'test@example.com')->count());
    }
}
