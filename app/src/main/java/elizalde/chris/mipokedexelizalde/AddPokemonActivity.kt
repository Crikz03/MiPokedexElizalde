package elizalde.chris.mipokedexelizalde

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.database.FirebaseDatabase
import elizalde.chris.mypokedex.storage.ImageCloud

class AddPokemonActivity : AppCompatActivity() {

    private lateinit var thumbnail: ImageView
    private var uri: Uri? = null
    private lateinit var cloudinary: ImageCloud
    private lateinit var etPokemonNumber: EditText
    private lateinit var etPokemonName: EditText
    private lateinit var btnSelectImage: Button
    private lateinit var btnSave: Button

    private val db = FirebaseDatabase.getInstance().getReference("pokemons")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_pokemon)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cloudinary = ImageCloud()
        cloudinary.initCloudinary(this)


        cloudinary.initCloudinary(this)
        etPokemonNumber = findViewById(R.id.pokemonNumber)
        etPokemonName = findViewById(R.id.pokemonName)
        btnSelectImage = findViewById(R.id.imagePicker)
        btnSave = findViewById(R.id.savePokemon)
        thumbnail = findViewById(R.id.pokemonImage)

        val galleryLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { selectedUri ->
            selectedUri?.let {
                changeImage(it)
                this.uri = it
            }
        }
        setupListeners(galleryLauncher)

    }

    private fun setupListeners(galleryLauncher: ActivityResultLauncher<String>) {
        btnSelectImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnSave.setOnClickListener {
            savePokemon()
        }
    }

    private fun savePokemon() {
        val numberText = etPokemonNumber.text.toString().trim()
        val name = etPokemonName.text.toString().trim()

        if (numberText.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Ingrese número y nombre del Pokémon", Toast.LENGTH_SHORT).show()
            return
        }

        val number = numberText.toIntOrNull()
        if (number == null) {
            Toast.makeText(this, "El número debe ser un valor válido", Toast.LENGTH_SHORT).show()
            return
        }

        if (uri == null) {
            Toast.makeText(this, "Seleccione una imagen del Pokémon", Toast.LENGTH_SHORT).show()
            return
        }

        btnSave.isEnabled = false
        btnSave.text = "Subiendo..."

        cloudinary.uploadImage(
            imageUri = uri!!,
            onSuccess = { imageUrl ->
                runOnUiThread {
                    savePokemonToFirestore(number, name, imageUrl)
                    finish()
                }
            },
            onError = { errorMessage ->
                runOnUiThread {
                    btnSave.isEnabled = true
                    btnSave.text = "Guardar Pokémon"
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    Log.e("UPLOAD_ERROR", errorMessage)
                }
            }
        )
    }

    private fun savePokemonToFirestore(number: Int, name: String, imageUrl: String) {

        val pokemon = Pokemon(
            name,number,imageUrl
        )

        db.push().setValue(pokemon)
    }

    private fun changeImage(uri: Uri) {
        try {
            thumbnail.setImageURI(uri)
        } catch (e: Exception) {
            Toast.makeText(this, "Hubo un error al mostrar la imagen", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
}