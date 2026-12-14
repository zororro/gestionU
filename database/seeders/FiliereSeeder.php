<?php

namespace Database\Seeders;

use App\Models\Filiere;
use Illuminate\Database\Seeder;

class FiliereSeeder extends Seeder
{
    public function run(): void
    {
        $filieres = [
            ['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel'],
            ['code' => 'GEST', 'nom' => 'Gestion', 'description' => 'Comptabilité et gestion'],
            ['code' => 'DROI', 'nom' => 'Droit', 'description' => 'Droit des affaires'],
        ];

        foreach ($filieres as $filiere) {
            Filiere::firstOrCreate(
                ['code' => $filiere['code']],
                [
                    'nom' => $filiere['nom'],
                    'description' => $filiere['description'],
                ]
            );
        }
    }
}
