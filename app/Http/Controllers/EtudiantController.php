<?php

namespace App\Http\Controllers;

use App\Models\Etudiant;
use Illuminate\Http\Request;

class EtudiantController extends Controller
{
    /**
     * Liste des étudiants avec recherche par nom, prénom ou matricule.
     */
    public function index(Request $request)
    {
        $q = trim((string) $request->input('q', ''));

        $etudiants = Etudiant::with('filiere')
            ->when($q !== '', function ($query) use ($q) {
                $query->where(function ($subQuery) use ($q) {
                    $subQuery->where('nom', 'like', "%{$q}%")
                        ->orWhere('prenom', 'like', "%{$q}%")
                        ->orWhere('matricule', 'like', "%{$q}%");
                });
            })
            ->orderBy('nom')
            ->orderBy('prenom')
            ->paginate(10)
            ->withQueryString();

        return view('etudiants.index', compact('etudiants', 'q'));
    }

    /**
     * Affiche les détails d'un étudiant.
     */
    public function show(Etudiant $etudiant)
    {
        $etudiant->load('filiere');

        return view('etudiants.show', compact('etudiant'));
    }
}
