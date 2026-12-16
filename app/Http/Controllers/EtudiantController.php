<?php

namespace App\Http\Controllers;

use App\Http\Requests\StoreEtudiantRequest;
use App\Http\Requests\UpdateEtudiantRequest;
use App\Models\Etudiant;
use App\Models\Filiere;
use Illuminate\Contracts\View\View;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class EtudiantController extends Controller
{
    /**
     * Liste des étudiants avec recherche par nom, prénom, matricule ou e-mail.
     */
    public function index(Request $request): View
    {
        $q = trim((string) $request->input('q', ''));

        $etudiants = Etudiant::with('filiere')
            ->when($q !== '', function ($query) use ($q) {
                $query->where(function ($subQuery) use ($q) {
                    $subQuery->where('nom', 'like', "%{$q}%")
                        ->orWhere('prenom', 'like', "%{$q}%")
                        ->orWhere('matricule', 'like', "%{$q}%")
                        ->orWhere('email', 'like', "%{$q}%");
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

    public function uploadPhoto(Request $request, Etudiant $etudiant): RedirectResponse
    {
        $validated = $request->validate([
            'photo' => ['required', 'image', 'mimes:jpg,jpeg,png', 'max:2048'],
        ], [
            'photo.required' => 'La photo est obligatoire.',
            'photo.image' => 'Le fichier envoyé doit être une image.',
            'photo.mimes' => 'La photo doit être au format JPG, JPEG ou PNG.',
            'photo.max' => 'La photo ne doit pas dépasser 2 Mo.',
        ]);

        $oldPhoto = $etudiant->photo;
        $path = $validated['photo']->store('photos', 'public');
        $etudiant->update(['photo' => $path]);

        if ($oldPhoto && $oldPhoto !== $path) {
            Storage::disk('public')->delete($oldPhoto);
        }

        return redirect()
            ->route('etudiants.show', $etudiant)
            ->with('success', 'Photo envoyée avec succès.');
    }
}
