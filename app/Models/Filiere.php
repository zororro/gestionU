<?php

namespace App\Models;

use Database\Factories\FiliereFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Filiere extends Model
{
    /** @use HasFactory<FiliereFactory> */
    use HasFactory;

    protected $fillable = ['code', 'nom', 'description'];

    public function etudiants(): HasMany
    {
        return $this->hasMany(Etudiant::class);
    }

    public function cours(): HasMany
    {
        return $this->hasMany(Cours::class);
    }
}
