package elizalde.chris.mipokedexelizalde

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PokemonAdapter(private var pokemones: List<Pokemon>,
    private val onItemClick: (Pokemon) -> Unit
): RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pokemon, parent, false)
        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        holder.bind(pokemones[position])
    }

    override fun getItemCount(): Int = pokemones.size

    /**
     * Actualiza la lista de movimientos
     */
    fun actualizarPokemones(nuevosPokemones: List<Pokemon>) {
        pokemones = nuevosPokemones
        notifyDataSetChanged()
    }

    inner class PokemonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPokemon: ImageView = itemView.findViewById(R.id.imgPokemon)
        private val tvPokemonNumber: TextView = itemView.findViewById(R.id.txtPokemonNumber)
        private val tvPokemonName: TextView = itemView.findViewById(R.id.txtPokemonName)


        fun bind(pokemon: Pokemon) {
            tvPokemonNumber.text = pokemon.number.toString()
            tvPokemonName.text = pokemon.name

            if (pokemon.imageUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(pokemon.imageUrl)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_background)
                    .into(ivPokemon)
            } else {
                ivPokemon.setImageResource(R.drawable.ic_launcher_foreground)
            }

            itemView.setOnClickListener {
                onItemClick(pokemon)
            }
        }
    }


}