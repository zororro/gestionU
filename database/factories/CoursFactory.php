<?php

namespace Database\Factories;

use App\Models\Cours;
use App\Models\Enseignant;
use App\Models\Filiere;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<Cours>
 */
class CoursFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'code' => strtoupper(fake()->unique()->bothify('CRS-###')),
            'intitule' => fake()->sentence(3),
            'description' => fake()->sentence(),
            'volume_horaire' => fake()->numberBetween(15, 60),
            'filiere_id' => Filiere::factory(),
            'enseignant_id' => Enseignant::factory(),
        ];
    }
}
