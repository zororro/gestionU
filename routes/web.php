<?php

use Illuminate\Support\Facades\Route;
use App\Models\Filiere;

Route::get('/', function () {
    return view('welcome');
}); 
Route::get('/filieres', function () {
    $filieres = Filiere::all();
    return view('filieres.index', ['filieres' => $filieres]);
});
