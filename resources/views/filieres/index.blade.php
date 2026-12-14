@extends('layouts.app')

@section('title', 'Filières')

@section('content')
    <div class="card">
        <h1>Liste des filières</h1>
        <p>Filières disponibles au sein de l'université.</p>

        @if ($filieres->isEmpty())
            <p>Aucune filière enregistrée.</p>
        @else
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Nom</th>
                            <th>Description</th>
                        </tr>
                    </thead>
                    <tbody>
                        @foreach ($filieres as $filiere)
                            <tr>
                                <td><span class="badge">{{ $filiere->code }}</span></td>
                                <td>{{ $filiere->nom }}</td>
                                <td>{{ $filiere->description ?? '—' }}</td>
                            </tr>
                        @endforeach
                    </tbody>
                </table>
            </div>
        @endif
    </div>
@endsection
