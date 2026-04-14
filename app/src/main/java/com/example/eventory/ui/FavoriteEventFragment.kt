package com.example.eventory.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventory.adapter.EventAdapter
import com.example.eventory.databinding.FragmentFavoriteEventBinding

class FavoriteEventFragment : Fragment() {
    private var _binding: FragmentFavoriteEventBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteEventBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory: ViewModelFactory = ViewModelFactory.getInstance(requireActivity())
        val viewModel: EventViewModel by viewModels { factory }

        val eventAdapter = EventAdapter { event ->
            viewModel.setFavoriteEvent(event, !event.isFavorite)
        }

        binding.rvMenu.apply {
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
            adapter = eventAdapter
        }

        viewModel.getFavoriteEvents().observe(viewLifecycleOwner) { favoriteEvents ->
            binding.progressBar.visibility = View.GONE
            eventAdapter.submitList(favoriteEvents)
            if (favoriteEvents.isEmpty()) {
                binding.tvNoFavorites.visibility = View.VISIBLE
            } else {
                binding.tvNoFavorites.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
