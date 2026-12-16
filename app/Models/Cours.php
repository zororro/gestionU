<?php

namespace App\Models;

use Database\Factories\CoursFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Cours extends Model
{
    /** @use HasFactory<CoursFactory> */
    use HasFactory;

    protected $table = 'cours';

    protected $fillable = [
        'code',
        'intitule',
        'description',
        'volume_horaire',
        'filiere_id',
        'enseignant_id',
    ];

    /**
     * @return array<string, string>
     */
    protected function casts(): array
    {
        return [
            'volume_horaire' => 'integer',
            'filiere_id' => 'integer',
            'enseignant_id' => 'integer',
        ];
    }

    public function filiere(): BelongsTo
    {
        return $this->belongsTo(Filiere::class);
    }

    public function enseignant(): BelongsTo
    {
        return $this->belongsTo(Enseignant::class);
    }
}
