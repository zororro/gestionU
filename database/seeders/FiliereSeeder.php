<?php

namespace Database\Seeders;

use App\Models\Filiere;
use Illuminate\Database\Seeder;

class FiliereSeeder extends Seeder
{
    public function run(): void
    {
        Filiere::create(['code' => 'INFO', 'nom' => 'Informatique', 'description' => 'Génie logiciel']);
        Filiere::create(['code' => 'GEST', 'nom' => 'Gestion', 'description' => 'Comptabilité et gestion']);
        Filiere::create(['code' => 'DROI', 'nom' => 'Droit', 'description' => 'Droit des affaires']);
    }
}