package com.example.eventory.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.example.eventory.data.worker.DailyReminderWorker
import com.example.eventory.databinding.FragmentSettingBinding
import java.util.concurrent.TimeUnit

class SettingFragment : Fragment() {
    private var _binding: FragmentSettingBinding? = null
    private val binding get() = _binding!!
    private val eventViewModel: EventViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }
    private lateinit var workManager: WorkManager
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                startPeriodicTask()
                eventViewModel.saveReminderSetting(true)
                Toast.makeText(requireContext(), "Reminder Diaktifkan", Toast.LENGTH_SHORT).show()
            } else {
                binding.switchDailyReminder.isChecked = false
                eventViewModel.saveReminderSetting(false)
                Toast.makeText(requireContext(), "Izin Notifikasi Ditolak", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        workManager = WorkManager.getInstance(requireContext())

        eventViewModel.getThemeSettings().observe(viewLifecycleOwner) { isDarkModeActive ->
            if (isDarkModeActive) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            binding.switchTheme.isChecked = isDarkModeActive
        }

        eventViewModel.getReminderSettings().observe(viewLifecycleOwner) { isReminderActive ->
            binding.switchDailyReminder.isChecked = isReminderActive
        }

        binding.switchTheme.setOnClickListener {
            eventViewModel.saveThemeSetting(binding.switchTheme.isChecked)
        }

        binding.switchDailyReminder.setOnClickListener {
            val isChecked = binding.switchDailyReminder.isChecked
            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        startPeriodicTask()
                        eventViewModel.saveReminderSetting(true)
                    }
                } else {
                    startPeriodicTask()
                    eventViewModel.saveReminderSetting(true)
                }
            } else {
                cancelPeriodicTask()
                eventViewModel.saveReminderSetting(false)
            }
        }
    }
    private fun startPeriodicTask() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicWorkRequest = PeriodicWorkRequest.Builder(
            DailyReminderWorker::class.java,
            1, // Interval 1 Hari sesuai kriteria
            TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .addTag(REMINDER_WORK_TAG)
            .build()

        workManager.enqueueUniquePeriodicWork(
            REMINDER_WORK_TAG,
            ExistingPeriodicWorkPolicy.REPLACE,
            periodicWorkRequest
        )
    }
    private fun cancelPeriodicTask() {
        workManager.cancelUniqueWork(REMINDER_WORK_TAG)
        Toast.makeText(requireContext(), "Reminder Dimatikan", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    companion object {
        private const val REMINDER_WORK_TAG = "daily_reminder_work"
    }
}
