<?php

use App\Http\Controllers\Api\AuthApiController;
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
        ],
    ]);
});

Route::get('/filieres', [FiliereApiController::class, 'index']);
Route::get('/stats', [StatsApiController::class, 'index']);

Route::post('/register', [AuthApiController::class, 'register']);
Route::post('/login', [AuthApiController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/logout', [AuthApiController::class, 'logout']);
    Route::get('/etudiants', [EtudiantApiController::class, 'index']);
    Route::post('/etudiants', [EtudiantApiController::class, 'store']);
    Route::get('/etudiants/{id}', [EtudiantApiController::class, 'show']);
    Route::put('/etudiants/{id}', [EtudiantApiController::class, 'update']);
    Route::post('/etudiants/{id}/photo', [EtudiantApiController::class, 'uploadPhoto']);
});
