<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\FiliereResource;
use App\Models\Filiere;

class FiliereApiController extends Controller
{
    /**
     * Renvoie la liste des filières en JSON.
     */
    public function index()
    {
        $filieres = Filiere::orderBy('code')->get();

        return FiliereResource::collection($filieres);
    }
}
