<?php

namespace Database\Seeders;

use App\Models\Cours;
use App\Models\Enseignant;
use App\Models\Filiere;
use Illuminate\Database\Seeder;

class CoursSeeder extends Seeder
{
    /**
     * Insère des cours fictifs sans créer de doublons.
     */
    public function run(): void
    {
        $info = Filiere::where('code', 'INFO')->first();
        $gest = Filiere::where('code', 'GEST')->first();
        $droi = Filiere::where('code', 'DROI')->first();

        $camara = Enseignant::where('email', 'moussa.camara@gestionu.edu')->first();
        $sidibe = Enseignant::where('email', 'kadiatou.sidibe@gestionu.edu')->first();
        $dembele = Enseignant::where('email', 'souleymane.dembele@gestionu.edu')->first();
        $cisse = Enseignant::where('email', 'hawa.cisse@gestionu.edu')->first();

        $cours = [
            [
                'code' => 'INFO-301',
                'intitule' => 'Développement d’API REST avec Laravel',
                'description' => 'Conception de services web JSON, Eloquent et authentification Sanctum.',
                'volume_horaire' => 45,
                'filiere_id' => $info?->id,
                'enseignant_id' => $camara?->id,
            ],
            [
                'code' => 'INFO-204',
                'intitule' => 'Administration de bases de données MySQL',
                'description' => 'Modélisation relationnelle, requêtes SQL et optimisation.',
                'volume_horaire' => 36,
                'filiere_id' => $info?->id,
                'enseignant_id' => $sidibe?->id,
            ],
            [
                'code' => 'GEST-105',
                'intitule' => 'Comptabilité générale',
                'description' => 'Principes comptables, bilan et compte de résultat.',
                'volume_horaire' => 40,
                'filiere_id' => $gest?->id,
                'enseignant_id' => $dembele?->id,
            ],
            [
                'code' => 'DROI-201',
                'intitule' => 'Droit commercial et des sociétés',
                'description' => 'Statut juridique des entreprises et contrats commerciaux.',
                'volume_horaire' => 30,
                'filiere_id' => $droi?->id,
                'enseignant_id' => $cisse?->id,
            ],
        ];

        foreach ($cours as $data) {
            if ($data['filiere_id'] === null || $data['enseignant_id'] === null) {
                continue;
            }

            Cours::firstOrCreate(
                ['code' => $data['code']],
                [
                    'intitule' => $data['intitule'],
                    'description' => $data['description'],
                    'volume_horaire' => $data['volume_horaire'],
                    'filiere_id' => $data['filiere_id'],
                    'enseignant_id' => $data['enseignant_id'],
                ]
            );
        }
    }
}
