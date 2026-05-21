package com.example.cinetrack.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import android.widget.Spinner
import android.widget.ToggleButton
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.cinetrack.R
import com.example.cinetrack.adapter.MovieAdapter
import com.example.cinetrack.databinding.FragmentSearchBinding
import com.example.cinetrack.model.Movie
import com.example.cinetrack.model.Resource

// Ch.6: Fragment avec son propre cycle de vie
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: MovieAdapter

    // Vues issues du layout <merge> + <include> — ViewBinding ne les génère pas
    // automatiquement pour ce cas, on les récupère manuellement via findViewById
    private lateinit var searchView: SearchView
    private lateinit var spinnerSort: Spinner
    private lateinit var toggleTopRated: ToggleButton

    private companion object {
        const val KEY_QUERY = "search_query"
    }

    // Ch.6: onCreateView — gonfler le layout du fragment
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ch.4: récupération des vues depuis le layout <merge> inclus via <include>
        searchView     = view.findViewById(R.id.searchView)
        spinnerSort    = view.findViewById(R.id.spinnerSort)
        toggleTopRated = view.findViewById(R.id.toggleTopRated)

        setupRecyclerView()
        setupSpinner()        // Ch.4: Spinner + ArrayAdapter
        setupToggleButton()   // Ch.4: ToggleButton
        setupSearchView()     // SearchView
        observeViewModel()

        // Ch.2: restaurer la requête si l'écran a été recréé (ex: rotation)
        savedInstanceState?.getString(KEY_QUERY)?.let { query ->
            if (query.isNotBlank()) searchView.setQuery(query, true)
        }
    }

    // Ch.2: sauvegarder l'état avant destruction
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::searchView.isInitialized) {
            outState.putString(KEY_QUERY, searchView.query?.toString() ?: "")
        }
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter { movie -> navigateToDetail(movie) }
        binding.rvSearchResults.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvSearchResults.adapter = adapter
    }

    // Ch.4: Spinner avec ArrayAdapter — critères de tri
    private fun setupSpinner() {
        val criteria = listOf("Popularité", "Note", "Date de sortie")
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            criteria
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerSort.adapter = spinnerAdapter

        // Ch.4: OnItemSelectedListener — réagit à la sélection dans le Spinner
        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                viewModel.sortResults(criteria[pos])
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    // Ch.4: ToggleButton avec OnCheckedChangeListener
    private fun setupToggleButton() {
        toggleTopRated.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            filterTopRated(isChecked)
        }
    }

    private fun filterTopRated(topRatedOnly: Boolean) {
        val current = (viewModel.results.value as? Resource.Success)?.data ?: return
        val filtered = if (topRatedOnly) current.filter { it.voteAverage >= 7.0 } else current
        adapter.submitList(filtered)
    }

    // Ch.4: SearchView — déclenchement de la recherche
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.search(it) }
                searchView.clearFocus()
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean = false
        })
    }

    private fun observeViewModel() {
        viewModel.results.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.tvEmpty.visibility     = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    if (resource.data.isEmpty()) {
                        binding.tvEmpty.text       = "Aucun résultat trouvé"
                        binding.tvEmpty.visibility = View.VISIBLE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        val list = if (toggleTopRated.isChecked)
                            resource.data.filter { it.voteAverage >= 7.0 }
                        else
                            resource.data
                        adapter.submitList(list)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.tvEmpty.text           = resource.message
                    binding.tvEmpty.visibility     = View.VISIBLE
                }
            }
        }
    }

    // Ch.6: navigation vers MovieDetailFragment via Bundle
    private fun navigateToDetail(movie: Movie) {
        val bundle = Bundle().apply {
            putInt("movieId",        movie.id)
            putString("title",       movie.title)
            putString("overview",    movie.overview)
            putString("posterPath",  movie.posterPath)
            putString("backdrop",    movie.backdropPath)
            putDouble("rating",      movie.voteAverage)
            putString("releaseDate", movie.releaseDate)
        }
        findNavController().navigate(R.id.movieDetailFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
