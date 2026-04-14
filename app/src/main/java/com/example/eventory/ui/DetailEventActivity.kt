package com.example.eventory.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import com.bumptech.glide.Glide
import com.example.eventory.R
import com.example.eventory.data.Result
import com.example.eventory.data.local.entity.EventEntity
import com.example.eventory.data.response.ListEventsItem
import com.example.eventory.databinding.ActivityDetailEventBinding

class DetailEventActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailEventBinding
    private val viewModel: EventViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }
    private var currentEvent: ListEventsItem? = null
    private var isFavorite: Boolean = false

    companion object {
        const val EXTRA_ID = "extra_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val eventId = intent.getStringExtra(EXTRA_ID)

        if (eventId != null) {
            viewModel.getEventDetail(eventId).observe(this) { result ->
                when (result) {
                    is Result.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    is Result.Success -> {
                        binding.progressBar.visibility = View.GONE
                        val event = result.data
                        currentEvent = event
                        displayEventDetail(event)
                        observeFavoriteStatus(event.id)
                    }
                    is Result.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this, "Error: ${result.error}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.fabFavorite.setOnClickListener {
            currentEvent?.let { event ->
                val eventEntity = EventEntity(
                    id = event.id,
                    name = event.name,
                    mediaCover = event.mediaCover,
                    isFavorite = isFavorite,
                    type = "detail"
                )
                viewModel.setFavoriteEvent(eventEntity, !isFavorite)
                val message = if (!isFavorite) "Added to favorite" else "Removed from favorite"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun observeFavoriteStatus(id: Int) {
        viewModel.getFavoriteEvents().observe(this) { favoriteList ->
            isFavorite = favoriteList.any { it.id == id }
            updateFavoriteIcon(isFavorite)
        }
    }
    private fun updateFavoriteIcon(isFav: Boolean) {
        if (isFav) {
            binding.fabFavorite.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_favorite_active))
        } else {
            binding.fabFavorite.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_favorite_inactive))
        }
    }
    private fun displayEventDetail(event: ListEventsItem) {
        binding.tvTitleEvent.text = event.name
        binding.tvOwnerName.text = getString(R.string.organizer, event.ownerName)
        binding.tvEventTime.text = "${event.beginTime} - ${event.endTime}"
        
        val remainingQuota = event.quota - event.registrants
        binding.tvEventQuota.text = getString(R.string.remaining_quota, remainingQuota)

        binding.tvEventDescription.text = HtmlCompat.fromHtml(
            event.description,
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        Glide.with(this)
            .load(event.mediaCover)
            .placeholder(R.drawable.ic_broken_image_black)
            .into(binding.ivEventImage)
    }
}
