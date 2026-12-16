<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class UpdateEnseignantRequest extends FormRequest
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
        $enseignant = $this->route('enseignant') ?? $this->route('id');

        return [
            'nom' => ['required', 'string', 'max:100'],
            'prenom' => ['required', 'string', 'max:100'],
            'email' => [
                'required',
                'email',
                'max:150',
                Rule::unique('enseignants', 'email')->ignore($enseignant),
            ],
            'specialite' => ['required', 'string', 'max:150'],
            'telephone' => ['nullable', 'string', 'max:30'],
        ];
    }

    /**
     * @return array<string, string>
     */
    public function messages(): array
    {
        return [
            'nom.required' => 'Le nom de l’enseignant est obligatoire.',
            'prenom.required' => 'Le prénom de l’enseignant est obligatoire.',
            'email.required' => 'L’adresse e-mail est obligatoire.',
            'email.email' => 'L’adresse e-mail n’est pas valide.',
            'email.unique' => 'Cette adresse e-mail est déjà utilisée par un enseignant.',
            'specialite.required' => 'La spécialité est obligatoire.',
            'telephone.max' => 'Le numéro de téléphone ne doit pas dépasser 30 caractères.',
        ];
    }
}
