<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreEtudiantRequest;
use App\Http\Requests\UpdateEtudiantRequest;
use App\Http\Resources\EtudiantResource;
use App\Models\Etudiant;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Http\Response;
use Illuminate\Support\Facades\Storage;

class EtudiantApiController extends Controller
{
    /**
     * Renvoie la liste des étudiants (avec recherche ?q= par nom, prénom, matricule ou e-mail).
     */
    public function index(Request $request): AnonymousResourceCollection
    {
        $validated = $request->validate([
            'q' => ['nullable', 'string', 'max:100'],
            'page' => ['sometimes', 'integer', 'min:1'],
            'per_page' => ['sometimes', 'integer', 'min:1', 'max:100'],
            'sort' => ['sometimes', 'in:name,latest'],
        ], [
            'q.string' => 'Le terme de recherche doit être un texte valide.',
            'q.max' => 'Le terme de recherche ne doit pas dépasser 100 caractères.',
            'page.integer' => 'Le numéro de page doit être un nombre entier.',
            'page.min' => 'Le numéro de page doit être supérieur à zéro.',
            'per_page.integer' => 'Le nombre de résultats par page doit être un nombre entier.',
            'per_page.min' => 'Il faut afficher au moins un résultat par page.',
            'per_page.max' => 'Le nombre de résultats par page ne peut pas dépasser 100.',
            'sort.in' => 'Le tri demandé est invalide.',
        ]);

        $q = trim((string) ($validated['q'] ?? ''));

        $etudiants = Etudiant::query()
            ->with('filiere')
            ->when($q !== '', function ($query) use ($q) {
                $query->where(function ($subQuery) use ($q) {
                    $subQuery->where('nom', 'like', "%{$q}%")
                        ->orWhere('prenom', 'like', "%{$q}%")
                        ->orWhere('matricule', 'like', "%{$q}%")
                        ->orWhere('email', 'like', "%{$q}%");
                });
            })
            ->when(
                ($validated['sort'] ?? 'name') === 'latest',
                fn ($query) => $query->orderByDesc('created_at')->orderByDesc('id'),
                fn ($query) => $query->orderBy('nom')->orderBy('prenom')
            )
            ->paginate($validated['per_page'] ?? 15);

        return EtudiantResource::collection($etudiants);
    }

    /**
     * Renvoie les détails d'un étudiant avec sa filière.
     */
    public function show(string $id): JsonResponse|EtudiantResource
    {
        $etudiant = $this->findNumericRecord(Etudiant::class, $id, ['filiere']);

        if (! $etudiant) {
            return response()->json([
                'message' => 'Étudiant introuvable.',
            ], 404);
        }

        return new EtudiantResource($etudiant);
    }

    /**
     * Crée un nouvel étudiant.
     */
    public function store(StoreEtudiantRequest $request): JsonResponse
    {
        $etudiant = Etudiant::create($request->validated());
        $etudiant->load('filiere');

        return (new EtudiantResource($etudiant))
            ->response()
            ->setStatusCode(201);
    }

    /**
     * Met à jour un étudiant existant.
     */
    public function update(UpdateEtudiantRequest $request, string $id): JsonResponse
    {
        $etudiant = $this->findNumericRecord(Etudiant::class, $id, ['filiere']);

        if (! $etudiant) {
            return response()->json(['message' => 'Étudiant introuvable.'], 404);
        }

        $etudiant->update($request->validated());
        $etudiant->load('filiere');

        return (new EtudiantResource($etudiant))
            ->response()
            ->setStatusCode(200);
    }

    /**
     * Supprime un étudiant et sa photo éventuelle.
     */
    public function destroy(string $id): JsonResponse|Response
    {
        $etudiant = $this->findNumericRecord(Etudiant::class, $id);

        if (! $etudiant) {
            return response()->json(['message' => 'Étudiant introuvable.'], 404);
        }

        if ($etudiant->photo) {
            Storage::disk('public')->delete($etudiant->photo);
        }

        $etudiant->delete();

        return response()->noContent();
    }

    /**
     * Envoie ou remplace la photo d'un étudiant.
     */
    public function uploadPhoto(Request $request, string $id): JsonResponse
    {
        if (! ctype_digit($id)) {
            return response()->json(['message' => 'Étudiant introuvable.'], 404);
        }

        $validated = $request->validate([
            'photo' => ['required', 'image', 'mimes:jpg,jpeg,png', 'max:2048'],
        ], [
            'photo.required' => 'La photo est obligatoire.',
            'photo.image' => 'Le fichier envoyé doit être une image.',
            'photo.mimes' => 'La photo doit être au format JPG, JPEG ou PNG.',
            'photo.max' => 'La photo ne doit pas dépasser 2 Mo.',
        ]);

        $etudiant = Etudiant::find((int) $id);
        if (! $etudiant) {
            return response()->json(['message' => 'Étudiant introuvable.'], 404);
        }

        $oldPhoto = $etudiant->photo;
        $path = $validated['photo']->store('photos', 'public');
        $etudiant->update(['photo' => $path]);

        if ($oldPhoto && $oldPhoto !== $path) {
            Storage::disk('public')->delete($oldPhoto);
        }

        $etudiant->load('filiere');

        return (new EtudiantResource($etudiant))
            ->additional(['message' => 'Photo envoyée avec succès.'])
            ->response()
            ->setStatusCode(200);
    }
}
