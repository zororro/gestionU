<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;
use Illuminate\Support\Str;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::table('etudiants', function (Blueprint $table) {
            $table->string('email', 150)->nullable()->unique()->after('prenom');
            $table->string('telephone', 30)->nullable()->after('email');
            $table->date('date_naissance')->nullable()->after('telephone');
        });

        $etudiants = DB::table('etudiants')->orderBy('id')->get();
        foreach ($etudiants as $index => $etudiant) {
            $slug = Str::slug($etudiant->prenom.'.'.$etudiant->nom, '.');
            $email = $slug !== '' ? $slug.'@gestionu.edu' : 'etudiant'.$etudiant->id.'@gestionu.edu';
            if (DB::table('etudiants')->where('email', $email)->where('id', '!=', $etudiant->id)->exists()) {
                $email = Str::slug($etudiant->matricule, '-').'@gestionu.edu';
            }

            $telephone = sprintf('+223 70 00 %04d', $index + 1);
            $dateNaissance = sprintf('200%d-%02d-%02d', 1 + ($index % 5), 1 + ($index % 12), 10 + ($index % 18));

            DB::table('etudiants')
                ->where('id', $etudiant->id)
                ->update([
                    'email' => $etudiant->email ?? $email,
                    'telephone' => $etudiant->telephone ?? $telephone,
                    'date_naissance' => $etudiant->date_naissance ?? $dateNaissance,
                ]);
        }
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('etudiants', function (Blueprint $table) {
            $table->dropUnique(['email']);
            $table->dropColumn(['email', 'telephone', 'date_naissance']);
        });
    }
};
