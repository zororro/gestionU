<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class UpdateFiliereRequest extends FormRequest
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
        $filiere = $this->route('filiere') ?? $this->route('id');

        return [
            'code' => ['required', 'string', 'max:30', Rule::unique('filieres', 'code')->ignore($filiere)],
            'nom' => ['required', 'string', 'max:150'],
            'description' => ['nullable', 'string', 'max:500'],
        ];
    }

    /**
     * @return array<string, string>
     */
    public function messages(): array
    {
        return [
            'code.required' => 'Le code de la filière est obligatoire.',
            'code.max' => 'Le code de la filière ne doit pas dépasser 30 caractères.',
            'code.unique' => 'Ce code de filière est déjà utilisé.',
            'nom.required' => 'Le nom de la filière est obligatoire.',
            'nom.max' => 'Le nom de la filière ne doit pas dépasser 150 caractères.',
            'description.max' => 'La description ne doit pas dépasser 500 caractères.',
        ];
    }
}
