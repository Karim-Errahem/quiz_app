
package com.example.quizapp;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;



public class ProfileFragment extends Fragment {
    Button deconnect;
    Button update;
    String username, avatarName;
    int intscore, intscwin, intsclost, intscduowin, intscduolost, inthistsingwin, inthistsinlost, inthistduowin,
            inthistduolost, intsportsingwin, intsportsinglost, intsportduowin, intsportduolost, intartsingwin,
            intartsinlost, intartduowin, intartduolost;

    com.google.android.material.imageview.ShapeableImageView avatarImageView;
    TextView nom, score, scwin, sclos, scduowin, scduolos, histsingwin, hissinglost, histduowin, histduolost,
            sportsingwin, sportsinlost, sportduowin, sportduolost, artsingwin, artsinlost, artduowin, artduolost;

    public ProfileFragment() {

    }

    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        initializeViews(view);
        deconnect = view.findViewById(R.id.logoutButton);
        update = view.findViewById(R.id.updatebutton);

        if (getArguments() != null) {
            retrieveArguments();
            updateUI();
        } else {
            Log.w("ProfileFragment", "Aucun argument reçu pour les données utilisateur");
            Toast.makeText(getContext(), "Erreur : Données utilisateur manquantes", Toast.LENGTH_SHORT).show();
        }

        // Configuration des boutons
        update.setOnClickListener(v -> update());
        deconnect.setOnClickListener(v -> deconnct());
        return view;
    }


    private void initializeViews(View view) {

        nom = view.findViewById(R.id.user_Name);
        score = view.findViewById(R.id.userScoreprof);
        scwin = view.findViewById(R.id.singsciencewin);
        sclos = view.findViewById(R.id.singsciencelost);
        scduowin = view.findViewById(R.id.scduoscwin);
        scduolos = view.findViewById(R.id.scduolost);
        histsingwin = view.findViewById(R.id.hist_winsing);
        hissinglost = view.findViewById(R.id.histlostsing);
        histduowin = view.findViewById(R.id.histduowin);
        histduolost = view.findViewById(R.id.histduolost);
        sportsingwin = view.findViewById(R.id.sportsingwin);
        sportsinlost = view.findViewById(R.id.sportsinglost);
        sportduowin = view.findViewById(R.id.sportduowin);
        sportduolost = view.findViewById(R.id.sportduolost);
        artsingwin = view.findViewById(R.id.artsingwin);
        artsinlost = view.findViewById(R.id.artsinglost);
        artduowin = view.findViewById(R.id.artduowin);
        artduolost = view.findViewById(R.id.artduolost);
        avatarImageView = view.findViewById(R.id.avatar);
    }

    private void retrieveArguments() {
        username = getArguments().getString("username", "Utilisateur inconnu");
        avatarName = getArguments().getString("avatar", "person3");
        intscore = getArguments().getInt("score", 0);
        intscwin = getArguments().getInt("parte_ganier_single_science", 0);
        intsclost = getArguments().getInt("partie_perdu_single_science", 0);
        intscduolost = getArguments().getInt("partie_perdue_duo_science", 0);
        intscduowin = getArguments().getInt("parte_ganier_duo_science", 0);
        inthistsingwin = getArguments().getInt("partie_ganier_single_history", 0);
        inthistsinlost = getArguments().getInt("partie_perdu_single_history", 0);
        inthistduowin = getArguments().getInt("partie_ganier_duo_history", 0);
        inthistduolost = getArguments().getInt("partie_perdue_duo_history", 0);
        intsportsingwin = getArguments().getInt("parte_ganier_single_sport", 0);
        intsportsinglost = getArguments().getInt("partie_perdu_single_sport", 0);
        intsportduowin = getArguments().getInt("parte_ganier_duo_sport", 0);
        intsportduolost = getArguments().getInt("partie_perdu_duo_sport", 0);
        intartsingwin = getArguments().getInt("parte_ganier_single_art", 0);
        intartsinlost = getArguments().getInt("partie_perdu_single_art", 0);
        intartduowin = getArguments().getInt("parte_ganier_duo_art", 0);
        intartduolost = getArguments().getInt("partie_perdue_duo_art", 0);
    }

    private void loadAvatar(String avatarName) {
        try {
            int avatarResourceId = getResources().getIdentifier(avatarName, "drawable", requireContext().getPackageName());
            if (avatarResourceId != 0) {
                avatarImageView.setImageResource(avatarResourceId);
            } else {
                Log.w(TAG, "Avatar introuvable, chargement de l'avatar par défaut");
                avatarImageView.setImageResource(R.drawable.person3);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors du chargement de l'avatar : " + e.getMessage());
            avatarImageView.setImageResource(R.drawable.person3);
        }
    }

    private void updateUI() {
        Log.w("Erreur ici", "Aucun Button");

        nom.setText(username);
        score.setText(String.valueOf(intscore));
        scwin.setText("win " +String.valueOf(intscwin));
        sclos.setText("lost "+String.valueOf(intsclost));
        scduolos.setText("lost "+String.valueOf(intscduolost));
        scduowin.setText("win "+String.valueOf(intscduowin));
        histsingwin.setText("win "+String.valueOf(inthistsingwin));
        hissinglost.setText("lost "+String.valueOf(inthistsinlost));
        histduowin.setText("win "+String.valueOf(inthistduowin));
        histduolost.setText("lost "+String.valueOf(inthistduolost));
        sportsingwin.setText("win "+String.valueOf(intsportsingwin));
        sportsinlost.setText("lost "+String.valueOf(intsportsinglost));
        sportduowin.setText("win "+String.valueOf(intsportduowin));
        sportduolost.setText("lost "+String.valueOf(intsportduolost));
        artsingwin.setText("win "+String.valueOf(intartsingwin));
        artsinlost.setText("lost "+String.valueOf(intartsinlost));
        artduowin.setText("win "+String.valueOf(intartduowin));
        artduolost.setText("lost "+String.valueOf(intartduolost));
        loadAvatar(avatarName);
    }
    void deconnct(){
        Intent intent = new Intent(getActivity(),LoginActivity.class);
        startActivity(intent);
        getActivity().finish();

    }
    void update(){
        Intent intent = new Intent(getActivity(),UpdateActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
        getActivity().finish();

    }
}