<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreCoursRequest;
use App\Http\Requests\UpdateCoursRequest;
use App\Http\Resources\CoursResource;
use App\Models\Cours;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Http\Response;

class CoursApiController extends Controller
{
    /**
     * Renvoie la liste des cours (avec filtrage optionnel ?filiere_id= et ?enseignant_id=).
     */
    public function index(Request $request): AnonymousResourceCollection
    {
        $validated = $request->validate([
            'filiere_id' => ['nullable', 'integer', 'min:1'],
            'enseignant_id' => ['nullable', 'integer', 'min:1'],
        ], [
            'filiere_id.integer' => 'L’identifiant de la filière doit être un nombre entier.',
            'filiere_id.min' => 'L’identifiant de la filière doit être supérieur à zéro.',
            'enseignant_id.integer' => 'L’identifiant de l’enseignant doit être un nombre entier.',
            'enseignant_id.min' => 'L’identifiant de l’enseignant doit être supérieur à zéro.',
        ]);

        $cours = Cours::query()
            ->with(['filiere', 'enseignant'])
            ->when(
                isset($validated['filiere_id']),
                fn ($query) => $query->where('filiere_id', $validated['filiere_id'])
            )
            ->when(
                isset($validated['enseignant_id']),
                fn ($query) => $query->where('enseignant_id', $validated['enseignant_id'])
            )
            ->orderBy('code')
            ->get();

        return CoursResource::collection($cours);
    }

    /**
     * Crée un nouveau cours.
     */
    public function store(StoreCoursRequest $request): JsonResponse
    {
        $cours = Cours::create($request->validated());
        $cours->load(['filiere', 'enseignant']);

        return (new CoursResource($cours))
            ->response()
            ->setStatusCode(201);
    }

    /**
     * Renvoie les détails d'un cours avec sa filière et son enseignant.
     */
    public function show(string $id): JsonResponse|CoursResource
    {
        $cours = $this->findNumericRecord(Cours::class, $id, ['filiere', 'enseignant']);

        if (! $cours) {
            return response()->json(['message' => 'Cours introuvable.'], 404);
        }

        return new CoursResource($cours);
    }

    /**
     * Met à jour un cours existant.
     */
    public function update(UpdateCoursRequest $request, string $id): JsonResponse|CoursResource
    {
        $cours = $this->findNumericRecord(Cours::class, $id);

        if (! $cours) {
            return response()->json(['message' => 'Cours introuvable.'], 404);
        }

        $cours->update($request->validated());
        $cours->load(['filiere', 'enseignant']);

        return new CoursResource($cours);
    }

    /**
     * Supprime un cours.
     */
    public function destroy(string $id): JsonResponse|Response
    {
        $cours = $this->findNumericRecord(Cours::class, $id);

        if (! $cours) {
            return response()->json(['message' => 'Cours introuvable.'], 404);
        }

        $cours->delete();

        return response()->noContent();
    }
}
