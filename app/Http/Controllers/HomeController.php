<?php

namespace App\Http\Controllers;

use App\Models\Etudiant;
use App\Models\Filiere;
use Illuminate\Contracts\View\View;

class HomeController extends Controller
{
    /**
     * Affiche la page d'accueil de gestionU.
     */
    public function index(): View
    {
        $nbFilieres = Filiere::count();
        $nbEtudiants = Etudiant::count();
        $derniersEtudiants = auth()->check()
            ? Etudiant::with('filiere')->latest()->take(4)->get()
            : collect();

        return view('home', compact('nbFilieres', 'nbEtudiants', 'derniersEtudiants'));
    }
}
