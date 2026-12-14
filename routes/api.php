<?php

use App\Http\Controllers\Api\AuthApiController;
use App\Http\Controllers\Api\EtudiantApiController;
use App\Http\Controllers\Api\FiliereApiController;
use Illuminate\Support\Facades\Route;

Route::get('/filieres', [FiliereApiController::class, 'index']);

Route::post('/register', [AuthApiController::class, 'register']);
Route::post('/login', [AuthApiController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/logout', [AuthApiController::class, 'logout']);
    Route::get('/etudiants', [EtudiantApiController::class, 'index']);
    Route::get('/etudiants/{id}', [EtudiantApiController::class, 'show']);
});
use App\Http\Controllers\Api\StatsApiController;
Route::get('/stats', [StatsApiController::class, 'index']);
