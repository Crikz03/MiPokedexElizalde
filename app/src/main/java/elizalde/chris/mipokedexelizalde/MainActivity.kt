package elizalde.chris.mipokedexelizalde

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PokemonAdapter
    private lateinit var database: FirebaseDatabase
    private lateinit var pokemonReference: DatabaseReference

    // Lista para almacenar los Pokémon
    private val pokemonList = mutableListOf<Pokemon>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializar Firebase
        initFirebase()

        // Configurar RecyclerView
        setupRecyclerView()

        // Cargar Pokémon desde Firebase
        loadPokemonFromFirebase()

        val addPokemonBtn: Button = findViewById(R.id.addPokemon)
        addPokemonBtn.setOnClickListener {
            val intent: Intent = Intent(this, AddPokemonActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initFirebase() {
        database = FirebaseDatabase.getInstance()
        pokemonReference = database.getReference("pokemons")
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.listPokemons)
        adapter = PokemonAdapter(pokemonList) { pokemon ->
            // Manejar clic en Pokémon (opcional)
            showPokemonDetails(pokemon)
        }

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun loadPokemonFromFirebase() {
        pokemonReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                pokemonList.clear()

                for (pokemonSnapshot in snapshot.children) {
                    try {
                        val pokemon = pokemonSnapshot.getValue(Pokemon::class.java)
                        pokemon?.let {
                            pokemonList.add(it)
                        }
                    } catch (e: Exception) {
                        Log.e("Firebase", "Error al parsear Pokémon: ${e.message}")
                    }
                }

                // Ordenar por número de Pokémon
                pokemonList.sortBy { it.number }

                // Notificar al adapter
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Error al cargar Pokémon: ${error.message}")
                Toast.makeText(
                    this@MainActivity,
                    "Error al cargar Pokémon: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }



    private fun showPokemonDetails(pokemon: Pokemon) {
        // Aquí puedes mostrar detalles del Pokémon
        Toast.makeText(this, "Clic en: ${pokemon.name}", Toast.LENGTH_SHORT).show()

        // O abrir una nueva actividad de detalles
        // val intent = Intent(this, PokemonDetailActivity::class.java)
        // intent.putExtra("POKEMON", pokemon)
        // startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Recargar datos cuando la actividad se reanude
        loadPokemonFromFirebase()
    }
}