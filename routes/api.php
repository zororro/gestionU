<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\CoursApiController;
use App\Http\Controllers\Api\EnseignantApiController;
use App\Http\Controllers\Api\EtudiantApiController;
use App\Http\Controllers\Api\FiliereApiController;
use App\Http\Controllers\Api\StatsApiController;
use Illuminate\Support\Facades\App;
use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return response()->json([
        'message' => 'API GestionU disponible',
        'endpoints' => [
            'filieres' => '/api/filieres',
            'stats' => '/api/stats',
            'login' => '/api/login',
            'register' => '/api/register',
            'etudiants' => '/api/etudiants',
            'enseignants' => '/api/enseignants',
            'cours' => '/api/cours',
        ],
    ]);
});

Route::get('/stats', [StatsApiController::class, 'index']);

Route::post('/register', [AuthController::class, 'register']);
Route::post('/login', [AuthController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::get('/user', [AuthController::class, 'user']);
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/user_list', [AuthController::class, 'user_list']);

    Route::name('api.')->group(function () {
        Route::apiResource('filieres', FiliereApiController::class);
        Route::apiResource('enseignants', EnseignantApiController::class);
        Route::apiResource('etudiants', EtudiantApiController::class);
        Route::apiResource('cours', CoursApiController::class)
            ->parameters(['cours' => 'cours']);
    });

    Route::post('/etudiants/{id}/photo', [EtudiantApiController::class, 'uploadPhoto']);
});
