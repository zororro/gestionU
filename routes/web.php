<?php

use App\Http\Controllers\FiliereController;
use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return view('welcome');
});

Route::get('/filieres', [FiliereController::class, 'index']);