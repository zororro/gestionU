<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class UpdateCoursRequest extends FormRequest
{
    public function authorize(): bool
    {
        return $this->user() !== null;
    }

    /**
     * @return array<string, mixed>
     */
    public function rules(): array
    {
        $cours = $this->route('cour') ?? $this->route('cours') ?? $this->route('id');

        return [
            'code' => ['required', 'string', 'max:30', Rule::unique('cours', 'code')->ignore($cours)],
            'intitule' => ['required', 'string', 'max:150'],
            'description' => ['nullable', 'string', 'max:1000'],
            'volume_horaire' => ['required', 'integer', 'min:1', 'max:500'],
            'filiere_id' => ['required', 'integer', Rule::exists('filieres', 'id')],
            'enseignant_id' => ['required', 'integer', Rule::exists('enseignants', 'id')],
        ];
    }

    /**
     * @return array<string, string>
     */
    public function messages(): array
    {
        return [
            'code.required' => 'Le code du cours est obligatoire.',
            'code.unique' => 'Ce code de cours est déjà utilisé.',
            'intitule.required' => 'L’intitulé du cours est obligatoire.',
            'volume_horaire.required' => 'Le volume horaire est obligatoire.',
            'volume_horaire.integer' => 'Le volume horaire doit être un nombre entier.',
            'volume_horaire.min' => 'Le volume horaire doit être d’au moins 1 heure.',
            'volume_horaire.max' => 'Le volume horaire ne peut pas dépasser 500 heures.',
            'filiere_id.required' => 'La filière est obligatoire.',
            'filiere_id.exists' => 'La filière sélectionnée est introuvable.',
            'enseignant_id.required' => 'L’enseignant est obligatoire.',
            'enseignant_id.exists' => 'L’enseignant sélectionné est introuvable.',
        ];
    }
}
