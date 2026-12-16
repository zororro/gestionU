<?php

namespace App\Models;

use Database\Factories\EnseignantFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Enseignant extends Model
{
    /** @use HasFactory<EnseignantFactory> */
    use HasFactory;

    protected $fillable = [
        'nom',
        'prenom',
        'email',
        'specialite',
        'telephone',
    ];

    public function cours(): HasMany
    {
        return $this->hasMany(Cours::class);
    }
}
