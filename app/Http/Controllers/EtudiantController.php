<?php

namespace App\Http\Controllers;

use App\Http\Requests\StoreEtudiantRequest;
use App\Http\Requests\UpdateEtudiantRequest;
use App\Models\Etudiant;
use App\Models\Filiere;
use Illuminate\Contracts\View\View;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;

class EtudiantController extends Controller
{
    /**
     * Liste des étudiants avec recherche par nom, prénom ou matricule.
     */
    public function index(Request $request): View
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
    public function show(Etudiant $etudiant): View
    {
        $etudiant->load('filiere');

        return view('etudiants.show', compact('etudiant'));
    }

    public function create(): View
    {
        $filieres = Filiere::orderBy('nom')->get();

        return view('etudiants.create', compact('filieres'));
    }

    public function store(StoreEtudiantRequest $request): RedirectResponse
    {
        $etudiant = Etudiant::create($request->validated());

        return redirect()
            ->route('etudiants.show', $etudiant)
            ->with('success', 'Étudiant ajouté avec succès.');
    }

    public function edit(Etudiant $etudiant): View
    {
        $filieres = Filiere::orderBy('nom')->get();
        $etudiant->load('filiere');

        return view('etudiants.edit', compact('etudiant', 'filieres'));
    }

    public function update(UpdateEtudiantRequest $request, Etudiant $etudiant): RedirectResponse
    {
        $etudiant->update($request->validated());

        return redirect()
            ->route('etudiants.show', $etudiant)
            ->with('success', 'Étudiant modifié avec succès.');
    }
}
