<?php

namespace App\Http\Controllers;

use App\Models\Filiere;
use Illuminate\Contracts\View\View;

class FiliereController extends Controller
{
    public function index(): View
    {
        $filieres = Filiere::query()
            ->withCount('etudiants')
            ->orderBy('nom')
            ->get();

        return view('filieres.index', compact('filieres'));
    }
}
