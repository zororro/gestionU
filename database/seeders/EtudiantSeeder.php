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
            ['matricule' => 'ETU-2026-001', 'nom' => 'Diallo', 'prenom' => 'Aminata', 'filiere_id' => $info?->id],
            ['matricule' => 'ETU-2026-002', 'nom' => 'Traoré', 'prenom' => 'Moussa', 'filiere_id' => $info?->id],
            ['matricule' => 'ETU-2026-003', 'nom' => 'Coulibaly', 'prenom' => 'Fatoumata', 'filiere_id' => $gest?->id],
            ['matricule' => 'ETU-2026-004', 'nom' => 'Keïta', 'prenom' => 'Ibrahim', 'filiere_id' => $gest?->id],
            ['matricule' => 'ETU-2026-005', 'nom' => 'Konaté', 'prenom' => 'Mariam', 'filiere_id' => $droi?->id],
            ['matricule' => 'ETU-2026-006', 'nom' => 'Sangaré', 'prenom' => 'Oumar', 'filiere_id' => $droi?->id],
            ['matricule' => 'ETU-2026-007', 'nom' => 'Maïga', 'prenom' => 'Aïssata', 'filiere_id' => $info?->id],
            ['matricule' => 'ETU-2026-008', 'nom' => 'Touré', 'prenom' => 'Bakary', 'filiere_id' => $gest?->id],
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
                    'filiere_id' => $data['filiere_id'],
                ]
            );
        }
    }
}
