<?php

use App\Http\Controllers\AuthController;
use App\Http\Controllers\EtudiantController;
use App\Http\Controllers\FiliereController;
use App\Http\Controllers\HomeController;
use App\Models\Filiere;
use Illuminate\Support\Facades\Route;

Route::get('/', [HomeController::class, 'index'])->name('home');

Route::get('/filieres', [FiliereController::class, 'index'])->name('filieres.index');

Route::get('/filieres/{id}', function ($id) {
    $filiere = Filiere::findOrFail($id);

    return $filiere->nom;
})->name('filieres.show');

Route::middleware('guest')->group(function () {
    Route::get('/connexion', [AuthController::class, 'showLogin'])->name('login');
    Route::post('/connexion', [AuthController::class, 'login']);
    Route::get('/inscription', [AuthController::class, 'showRegister'])->name('register');
    Route::post('/inscription', [AuthController::class, 'register']);
});

Route::middleware('auth')->group(function () {
    Route::post('/deconnexion', [AuthController::class, 'logout'])->name('logout');
    Route::post('/etudiants/{etudiant}/photo', [EtudiantController::class, 'uploadPhoto'])
        ->name('etudiants.photo');
    Route::resource('etudiants', EtudiantController::class)->except(['destroy']);
});
