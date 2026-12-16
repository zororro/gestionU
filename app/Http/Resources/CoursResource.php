<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class CoursResource extends JsonResource
{
    /**
     * Transforme un cours en tableau JSON avec sa filière et son enseignant.
     *
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'code' => $this->code,
            'intitule' => $this->intitule,
            'description' => $this->description,
            'volume_horaire' => $this->volume_horaire,
            'filiere_id' => $this->filiere_id,
            'enseignant_id' => $this->enseignant_id,
            'filiere' => new FiliereResource($this->whenLoaded('filiere')),
            'enseignant' => new EnseignantResource($this->whenLoaded('enseignant')),
        ];
    }
}
