<?php

namespace Database\Factories;

use App\Models\Enseignant;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<Enseignant>
 */
class EnseignantFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'nom' => fake()->lastName(),
            'prenom' => fake()->firstName(),
            'email' => fake()->unique()->safeEmail(),
            'specialite' => fake()->randomElement([
                'Génie logiciel',
                'Bases de données',
                'Réseaux informatiques',
                'Comptabilité',
                'Droit des affaires',
            ]),
            'telephone' => fake()->numerify('+223 66 ## ## ##'),
        ];
    }
}
