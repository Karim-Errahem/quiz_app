package com.example.quizapp;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class classementFragment extends Fragment {
    RecyclerView recyclerView;
    ScoreAdapter noteAdapter;
    DatabaseReference databaseReference;
    private List<Users> topUsers = new ArrayList<>();

    private com.google.android.material.imageview.ShapeableImageView imageViewTop1, imageViewTop2, imageViewTop3;
    private TextView rankTop1, rankTop2, rankTop3;
    private TextView nameTop1, nameTop2, nameTop3;
    private TextView scoreTop1, scoreTop2, scoreTop3;
    public classementFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_classement, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewclassement);
        setupRecyclerView();
        imageViewTop1 = view.findViewById(R.id.imageViewTop1);
        imageViewTop2 = view.findViewById(R.id.imageViewTop2);
        imageViewTop3 = view.findViewById(R.id.imageViewTop3);
        rankTop1 = view.findViewById(R.id.rankTop1);
        rankTop2 = view.findViewById(R.id.rankTop2);
        rankTop3 = view.findViewById(R.id.rankTop3);
        nameTop1 = view.findViewById(R.id.nameTop1);
        nameTop2 = view.findViewById(R.id.nameTop2);
        nameTop3 = view.findViewById(R.id.nameTop3);
        scoreTop1 = view.findViewById(R.id.scoreTop1);
        scoreTop2 = view.findViewById(R.id.scoreTop2);
        scoreTop3 = view.findViewById(R.id.scoreTop3);

        loadTop3Users();
        return view;
    }

    void setupRecyclerView() {
        databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("users");

        // Requête Firebase pour récupérer les utilisateurs triés par score (croissant)
        Query query = databaseReference.orderByChild("score");

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Users> userList = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Users user = data.getValue(Users.class);
                    if (user != null  )  {
                        userList.add(user);
                    }
                }

                // Inverser la liste pour obtenir l'ordre décroissant
                Collections.reverse(userList);

                // Configurer le RecyclerView avec l'adaptateur
                noteAdapter = new ScoreAdapter(userList);
                recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                recyclerView.setAdapter(noteAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Erreur lors de la récupération des données : " + error.getMessage());
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        if (noteAdapter != null) {
            noteAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (noteAdapter != null) {

        }
    }
    private void loadTop3Users() {
        // Connexion à la base de données Firebase
        databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("users");

        databaseReference.orderByChild("score").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    topUsers.clear();
                    for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                        Users user = userSnapshot.getValue(Users.class);
                        if (user != null) {
                            topUsers.add(user);
                        }
                    }

                    // Trier les utilisateurs par score décroissant
                    Collections.sort(topUsers, new Comparator<Users>() {
                        @Override
                        public int compare(Users u1, Users u2) {
                            return Integer.compare(u2.getScore(), u1.getScore()); // Comparer par score décroissant
                        }
                    });

                    // Afficher les top 3 utilisateurs
                    if (topUsers.size() > 0) {
                        setUserData(rankTop1, nameTop1, scoreTop1, imageViewTop1, 1, topUsers.get(0));
                    }
                    if (topUsers.size() > 1) {
                        setUserData(rankTop2, nameTop2, scoreTop2, imageViewTop2, 2, topUsers.get(1));
                    }
                    if (topUsers.size() > 2) {
                        setUserData(rankTop3, nameTop3, scoreTop3, imageViewTop3, 3, topUsers.get(2));
                    }
                } else {
                    Log.e("Firebase", "Aucune donnée");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Erreur de lecture des données : " + error.getMessage());
            }
        });
    }

    private void setUserData(TextView rankView, TextView nameView, TextView scoreView, com.google.android.material.imageview.ShapeableImageView avatarView, int rank, Users user) {
        // Remplir les données dans la vue
        rankView.setText(String.valueOf(rank));
        nameView.setText(user.getName());
        scoreView.setText(String.valueOf(user.getScore()));

        // Charger l'avatar de l'utilisateur
        int avatarResourceId = getResources().getIdentifier(user.getAvatar(), "drawable", requireContext().getPackageName());
        if (avatarResourceId != 0) {
            avatarView.setImageResource(avatarResourceId);
        } else {
            avatarView.setImageResource(R.drawable.person3); // Valeur par défaut si l'avatar n'existe pas
        }
    }
}
