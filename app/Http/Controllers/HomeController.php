<?php

namespace App\Http\Controllers;

use App\Models\Etudiant;
use App\Models\Filiere;

class HomeController extends Controller
{
    /**
     * Affiche la page d'accueil de gestionU.
     */
    public function index()
    {
        $nbFilieres = Filiere::count();
        $nbEtudiants = Etudiant::count();

        return view('home', compact('nbFilieres', 'nbEtudiants'));
    }
}
