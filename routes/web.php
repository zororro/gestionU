<?php

use App\Http\Controllers\FiliereController;
use App\Models\Filiere;
use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return view('welcome');
});

Route::get('/filieres', [FiliereController::class, 'index']);

Route::get('/filieres/{id}', function ($id) {
    $filiere = Filiere::findOrFail($id);
    return $filiere->nom;
});