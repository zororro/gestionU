<h1>Liste des filières</h1>
<ul>
    @foreach ($filieres as $filiere)
        <li>{{ $filiere->code }} : {{ $filiere->nom }}</li>
    @endforeach
</ul>