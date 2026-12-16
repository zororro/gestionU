<?php

use App\Http\Controllers\Api\AuthApiController;
use App\Http\Controllers\Api\CoursApiController;
use App\Http\Controllers\Api\EnseignantApiController;
use App\Http\Controllers\Api\EtudiantApiController;
use App\Http\Controllers\Api\FiliereApiController;
use App\Http\Controllers\Api\StatsApiController;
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

Route::get('/filieres', [FiliereApiController::class, 'index']);
Route::get('/filieres/{id}', [FiliereApiController::class, 'show']);
Route::get('/stats', [StatsApiController::class, 'index']);

Route::post('/register', [AuthApiController::class, 'register']);
Route::post('/login', [AuthApiController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/logout', [AuthApiController::class, 'logout']);

    Route::post('/filieres', [FiliereApiController::class, 'store']);
    Route::match(['put', 'patch'], '/filieres/{id}', [FiliereApiController::class, 'update']);
    Route::delete('/filieres/{id}', [FiliereApiController::class, 'destroy']);

    Route::get('/etudiants', [EtudiantApiController::class, 'index']);
    Route::post('/etudiants', [EtudiantApiController::class, 'store']);
    Route::get('/etudiants/{id}', [EtudiantApiController::class, 'show']);
    Route::match(['put', 'patch'], '/etudiants/{id}', [EtudiantApiController::class, 'update']);
    Route::delete('/etudiants/{id}', [EtudiantApiController::class, 'destroy']);
    Route::post('/etudiants/{id}/photo', [EtudiantApiController::class, 'uploadPhoto']);

    Route::get('/enseignants', [EnseignantApiController::class, 'index']);
    Route::post('/enseignants', [EnseignantApiController::class, 'store']);
    Route::get('/enseignants/{id}', [EnseignantApiController::class, 'show']);
    Route::match(['put', 'patch'], '/enseignants/{id}', [EnseignantApiController::class, 'update']);
    Route::delete('/enseignants/{id}', [EnseignantApiController::class, 'destroy']);

    Route::get('/cours', [CoursApiController::class, 'index']);
    Route::post('/cours', [CoursApiController::class, 'store']);
    Route::get('/cours/{id}', [CoursApiController::class, 'show']);
    Route::match(['put', 'patch'], '/cours/{id}', [CoursApiController::class, 'update']);
    Route::delete('/cours/{id}', [CoursApiController::class, 'destroy']);
});
