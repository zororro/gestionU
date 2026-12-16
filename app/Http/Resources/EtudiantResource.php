<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class EtudiantResource extends JsonResource
{
    /**
     * Transforme un étudiant en tableau JSON avec sa filière.
     *
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        $host = $request->headers->get('host');
        $appUrl = parse_url(config('app.url', 'http://localhost'));
        $appHost = $appUrl['host'] ?? 'localhost';
        $appPort = $appUrl['port'] ?? null;
        $configuredHost = $appHost.($appPort ? ':'.$appPort : '');

        if (! $host || str_starts_with($host, 'localhost')) {
            $host = $configuredHost;
        }
        $scheme = str_starts_with(config('app.url', 'http://'), 'https://') ? 'https' : 'http';

        return [
            'id' => $this->id,
            'matricule' => $this->matricule,
            'nom' => $this->nom,
            'prenom' => $this->prenom,
            'email' => $this->email,
            'telephone' => $this->telephone,
            'date_naissance' => $this->date_naissance?->format('Y-m-d'),
            'filiere_id' => $this->filiere_id,
            'photo_url' => $this->photo
                ? $scheme.'://'.$host.'/storage/'.ltrim($this->photo, '/')
                : null,
            'filiere' => new FiliereResource($this->whenLoaded('filiere')),
        ];
    }
}
