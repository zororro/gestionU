<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreEnseignantRequest;
use App\Http\Requests\UpdateEnseignantRequest;
use App\Http\Resources\EnseignantResource;
use App\Models\Enseignant;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Http\Response;

class EnseignantApiController extends Controller
{
    /**
     * Renvoie la liste des enseignants.
     */
    public function index(): AnonymousResourceCollection
    {
        $enseignants = Enseignant::query()
            ->orderBy('nom')
            ->orderBy('prenom')
            ->get();

        return EnseignantResource::collection($enseignants);
    }

    /**
     * Crée un nouvel enseignant.
     */
    public function store(StoreEnseignantRequest $request): JsonResponse
    {
        $enseignant = Enseignant::create($request->validated());

        return (new EnseignantResource($enseignant))
            ->response()
            ->setStatusCode(201);
    }

    /**
     * Renvoie les détails d'un enseignant.
     */
    public function show(string $id): JsonResponse|EnseignantResource
    {
        $enseignant = $this->findNumericRecord(Enseignant::class, $id, ['cours']);

        if (! $enseignant) {
            return response()->json(['message' => 'Enseignant introuvable.'], 404);
        }

        return new EnseignantResource($enseignant);
    }

    /**
     * Met à jour un enseignant existant.
     */
    public function update(UpdateEnseignantRequest $request, string $id): JsonResponse|EnseignantResource
    {
        $enseignant = $this->findNumericRecord(Enseignant::class, $id);

        if (! $enseignant) {
            return response()->json(['message' => 'Enseignant introuvable.'], 404);
        }

        $enseignant->update($request->validated());

        return new EnseignantResource($enseignant);
    }

    /**
     * Supprime un enseignant uniquement s'il n'a aucun cours associé.
     */
    public function destroy(string $id): JsonResponse|Response
    {
        $enseignant = $this->findNumericRecord(Enseignant::class, $id);

        if (! $enseignant) {
            return response()->json(['message' => 'Enseignant introuvable.'], 404);
        }

        if ($enseignant->cours()->exists()) {
            return response()->json([
                'message' => 'Impossible de supprimer cet enseignant car il est associé à un ou plusieurs cours.',
            ], 409);
        }

        $enseignant->delete();

        return response()->noContent();
    }
}
