<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreFiliereRequest;
use App\Http\Requests\UpdateFiliereRequest;
use App\Http\Resources\FiliereResource;
use App\Models\Filiere;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Http\Response;

class FiliereApiController extends Controller
{
    /**
     * Renvoie la liste des filières en JSON.
     */
    public function index(): AnonymousResourceCollection
    {
        $filieres = Filiere::orderBy('code')->get();

        return FiliereResource::collection($filieres);
    }

    /**
     * Crée une nouvelle filière.
     */
    public function store(StoreFiliereRequest $request): JsonResponse
    {
        $filiere = Filiere::create($request->validated());

        return (new FiliereResource($filiere))
            ->response()
            ->setStatusCode(201);
    }

    /**
     * Renvoie les détails d'une filière.
     */
    public function show(string $id): JsonResponse|FiliereResource
    {
        $filiere = $this->findNumericRecord(Filiere::class, $id);

        if (! $filiere) {
            return response()->json(['message' => 'Filière introuvable.'], 404);
        }

        return new FiliereResource($filiere);
    }

    /**
     * Met à jour une filière existante.
     */
    public function update(UpdateFiliereRequest $request, string $id): JsonResponse|FiliereResource
    {
        $filiere = $this->findNumericRecord(Filiere::class, $id);

        if (! $filiere) {
            return response()->json(['message' => 'Filière introuvable.'], 404);
        }

        $filiere->update($request->validated());

        return new FiliereResource($filiere);
    }

    /**
     * Supprime une filière uniquement si aucun étudiant ni cours n'y est lié.
     */
    public function destroy(string $id): JsonResponse|Response
    {
        $filiere = $this->findNumericRecord(Filiere::class, $id);

        if (! $filiere) {
            return response()->json(['message' => 'Filière introuvable.'], 404);
        }

        if ($filiere->etudiants()->exists() || $filiere->cours()->exists()) {
            return response()->json([
                'message' => 'Impossible de supprimer cette filière car elle contient des étudiants ou des cours associés.',
            ], 409);
        }

        $filiere->delete();

        return response()->noContent();
    }
}
