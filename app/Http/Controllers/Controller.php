<?php

namespace App\Http\Controllers;

use Illuminate\Database\Eloquent\Model;

abstract class Controller
{
    /**
     * Recherche un enregistrement par identifiant numérique entier positif.
     *
     * @template TModel of Model
     *
     * @param  class-string<TModel>  $modelClass
     * @param  array<int, string>  $with
     * @return TModel|null
     */
    protected function findNumericRecord(string $modelClass, string $id, array $with = []): ?Model
    {
        if (! ctype_digit($id)) {
            return null;
        }

        return $modelClass::query()->with($with)->find((int) $id);
    }
}
