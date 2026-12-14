<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\EtudiantResource;
use App\Models\Etudiant;
use Illuminate\Http\Request;

class EtudiantApiController extends Controller
{
    /**
     * Renvoie la liste des étudiants (avec recherche ?q= par nom, prénom ou matricule).
     */
    public function index(Request $request)
    {
        $validated = $request->validate([
            'q' => ['nullable', 'string', 'max:100'],
        ], [
            'q.string' => 'Le terme de recherche doit être un texte valide.',
            'q.max' => 'Le terme de recherche ne doit pas dépasser 100 caractères.',
        ]);

        $q = trim((string) ($validated['q'] ?? ''));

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
            ->get();

        return EtudiantResource::collection($etudiants);
    }

    /**
     * Renvoie les détails d'un étudiant avec sa filière.
     */
    public function show($id)
    {
        $etudiant = Etudiant::with('filiere')->find($id);

        if (! $etudiant) {
            return response()->json([
                'message' => 'Étudiant introuvable.',
            ], 404);
        }

        return new EtudiantResource($etudiant);
    }
}
