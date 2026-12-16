<?php

namespace Database\Seeders;

use App\Models\Etudiant;
use App\Models\Filiere;
use Illuminate\Database\Seeder;

class EtudiantSeeder extends Seeder
{
    /**
     * Insère des étudiants fictifs sans créer de doublons.
     */
    public function run(): void
    {
        $info = Filiere::where('code', 'INFO')->first();
        $gest = Filiere::where('code', 'GEST')->first();
        $droi = Filiere::where('code', 'DROI')->first();

        $etudiants = [
            [
                'matricule' => 'ETU-2026-001',
                'nom' => 'Diallo',
                'prenom' => 'Aminata',
                'email' => 'aminata.diallo@gestionu.edu',
                'telephone' => '+223 70 00 0001',
                'date_naissance' => '2003-04-12',
                'filiere_id' => $info?->id,
            ],
            [
                'matricule' => 'ETU-2026-002',
                'nom' => 'Traoré',
                'prenom' => 'Moussa',
                'email' => 'moussa.traore@gestionu.edu',
                'telephone' => '+223 70 00 0002',
                'date_naissance' => '2002-09-18',
                'filiere_id' => $info?->id,
            ],
            [
                'matricule' => 'ETU-2026-003',
                'nom' => 'Coulibaly',
                'prenom' => 'Fatoumata',
                'email' => 'fatoumata.coulibaly@gestionu.edu',
                'telephone' => '+223 70 00 0003',
                'date_naissance' => '2004-01-25',
                'filiere_id' => $gest?->id,
            ],
            [
                'matricule' => 'ETU-2026-004',
                'nom' => 'Keïta',
                'prenom' => 'Ibrahim',
                'email' => 'ibrahim.keita@gestionu.edu',
                'telephone' => '+223 70 00 0004',
                'date_naissance' => '2001-11-07',
                'filiere_id' => $gest?->id,
            ],
            [
                'matricule' => 'ETU-2026-005',
                'nom' => 'Konaté',
                'prenom' => 'Mariam',
                'email' => 'mariam.konate@gestionu.edu',
                'telephone' => '+223 70 00 0005',
                'date_naissance' => '2003-06-14',
                'filiere_id' => $droi?->id,
            ],
            [
                'matricule' => 'ETU-2026-006',
                'nom' => 'Sangaré',
                'prenom' => 'Oumar',
                'email' => 'oumar.sangare@gestionu.edu',
                'telephone' => '+223 70 00 0006',
                'date_naissance' => '2002-03-22',
                'filiere_id' => $droi?->id,
            ],
            [
                'matricule' => 'ETU-2026-007',
                'nom' => 'Maïga',
                'prenom' => 'Aïssata',
                'email' => 'aissata.maiga@gestionu.edu',
                'telephone' => '+223 70 00 0007',
                'date_naissance' => '2004-08-03',
                'filiere_id' => $info?->id,
            ],
            [
                'matricule' => 'ETU-2026-008',
                'nom' => 'Touré',
                'prenom' => 'Bakary',
                'email' => 'bakary.toure@gestionu.edu',
                'telephone' => '+223 70 00 0008',
                'date_naissance' => '2003-12-19',
                'filiere_id' => $gest?->id,
            ],
        ];

        foreach ($etudiants as $data) {
            if ($data['filiere_id'] === null) {
                continue;
            }

            Etudiant::firstOrCreate(
                ['matricule' => $data['matricule']],
                [
                    'nom' => $data['nom'],
                    'prenom' => $data['prenom'],
                    'email' => $data['email'],
                    'telephone' => $data['telephone'],
                    'date_naissance' => $data['date_naissance'],
                    'filiere_id' => $data['filiere_id'],
                ]
            );
        }
    }
}
