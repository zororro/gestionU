<?php

namespace Database\Seeders;

use App\Models\Enseignant;
use Illuminate\Database\Seeder;

class EnseignantSeeder extends Seeder
{
    /**
     * Insère des enseignants fictifs sans créer de doublons.
     */
    public function run(): void
    {
        $enseignants = [
            [
                'nom' => 'Camara',
                'prenom' => 'Moussa',
                'email' => 'moussa.camara@gestionu.edu',
                'specialite' => 'Génie logiciel et API REST',
                'telephone' => '+223 66 00 0101',
            ],
            [
                'nom' => 'Sidibé',
                'prenom' => 'Kadiatou',
                'email' => 'kadiatou.sidibe@gestionu.edu',
                'specialite' => 'Bases de données',
                'telephone' => '+223 66 00 0102',
            ],
            [
                'nom' => 'Dembélé',
                'prenom' => 'Souleymane',
                'email' => 'souleymane.dembele@gestionu.edu',
                'specialite' => 'Comptabilité et finance',
                'telephone' => '+223 66 00 0103',
            ],
            [
                'nom' => 'Cissé',
                'prenom' => 'Hawa',
                'email' => 'hawa.cisse@gestionu.edu',
                'specialite' => 'Droit des affaires',
                'telephone' => '+223 66 00 0104',
            ],
        ];

        foreach ($enseignants as $enseignant) {
            Enseignant::firstOrCreate(
                ['email' => $enseignant['email']],
                [
                    'nom' => $enseignant['nom'],
                    'prenom' => $enseignant['prenom'],
                    'specialite' => $enseignant['specialite'],
                    'telephone' => $enseignant['telephone'],
                ]
            );
        }
    }
}
