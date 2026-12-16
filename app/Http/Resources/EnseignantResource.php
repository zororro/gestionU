<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class EnseignantResource extends JsonResource
{
    /**
     * Transforme un enseignant en tableau JSON.
     *
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'nom' => $this->nom,
            'prenom' => $this->prenom,
            'email' => $this->email,
            'specialite' => $this->specialite,
            'telephone' => $this->telephone,
            'cours_count' => $this->whenCounted('cours'),
            'cours' => CoursResource::collection($this->whenLoaded('cours')),
        ];
    }
}
