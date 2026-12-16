<?php

namespace Database\Factories;

use App\Models\Etudiant;
use App\Models\Filiere;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Str;

/**
 * @extends Factory<Etudiant>
 */
class EtudiantFactory extends Factory
{
    /**
     * Noms de famille maliens et ouest-africains.
     *
     * @var list<string>
     */
    private const NOMS = [
        'Diallo', 'Traoré', 'Coulibaly', 'Keïta', 'Konaté', 'Sangaré', 'Maïga', 'Touré',
        'Sidibé', 'Dembélé', 'Cissé', 'Camara', 'Diakité', 'Bâ', 'Sow', 'Koné',
        'Doumbia', 'Bagayoko', 'Kouyaté', 'Fofana', 'Sissoko', 'Tounkara', 'Samaké', 'Niang',
        'Diarra', 'Sanogo', 'Togola', 'Guindo', 'Kassambara', 'Tall',
    ];

    /**
     * Prénoms maliens et ouest-africains.
     *
     * @var list<string>
     */
    private const PRENOMS = [
        'Aminata', 'Moussa', 'Fatoumata', 'Ibrahim', 'Mariam', 'Oumar', 'Aïssata', 'Bakary',
        'Kadiatou', 'Souleymane', 'Hawa', 'Sékou', 'Ousmane', 'Salimata', 'Modibo', 'Rokia',
        'Adama', 'Nafissatou', 'Lassine', 'Bintou', 'Boubacar', 'Djénéba', 'Issa', 'Kadia',
        'Amadou', 'Assétou', 'Mamadou', 'Sira', 'Abdoulaye', 'Fanta',
    ];

    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        $nom = fake()->randomElement(self::NOMS);
        $prenom = fake()->randomElement(self::PRENOMS);
        $number = fake()->unique()->numberBetween(9, 99999);
        $slug = Str::slug($prenom.'.'.$nom, '.');
        $prefix = fake()->randomElement(['70', '76', '66', '79']);

        return [
            'matricule' => sprintf('ETU-2026-%03d', $number),
            'nom' => $nom,
            'prenom' => $prenom,
            'email' => $slug.'.'.$number.'@gestionu.edu',
            'telephone' => '+223 '.$prefix.' '.fake()->numerify('## ####'),
            'date_naissance' => fake()->dateTimeBetween('-25 years', '-18 years')->format('Y-m-d'),
            'filiere_id' => fn (): int => Filiere::query()->inRandomOrder()->value('id')
                ?? Filiere::factory()->create()->id,
        ];
    }
}
