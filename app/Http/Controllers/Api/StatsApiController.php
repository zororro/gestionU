<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Etudiant;
use App\Models\Filiere;
use Illuminate\Http\JsonResponse;

class StatsApiController extends Controller
{
    public function index(): JsonResponse
    {
        return response()->json([
            'data' => [
                'etudiants' => Etudiant::count(),
                'filieres' => Filiere::count(),
            ],
        ]);
    }
}
