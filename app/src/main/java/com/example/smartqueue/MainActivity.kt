package com.example.smartqueue

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.smartqueue.data.Role
import com.example.smartqueue.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private val viewModel: QueueViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    private val nav by lazy {
        (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
    }
    private var menuRole: Role? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (viewModel.account == null && nav.currentDestination?.id !in authScreens) {
            replaceSession(R.id.login)
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            openTab(item.itemId)
            true
        }

        nav.addOnDestinationChangedListener { _, destination, arguments ->
            val role = viewModel.account?.role
            val serviceName = arguments?.getString("serviceId")?.let(viewModel.queue::service)?.name
            binding.toolbar.title = serviceName ?: if (destination.id == R.id.login) {
                getString(R.string.app_name)
            } else {
                destination.label
            }

            val canGoUp = destination.id in detailScreens
            binding.toolbar.navigationIcon = if (canGoUp) {
                AppCompatResources.getDrawable(this, R.drawable.ic_arrow)
            } else {
                null
            }
            binding.toolbar.navigationContentDescription = getString(R.string.navigate_up)
            binding.toolbar.setNavigationOnClickListener { nav.navigateUp() }

            val tabs = binding.bottomNavigation
            tabs.isVisible = destination.id in userTabs || destination.id in staffTabs
            if (role != menuRole) {
                tabs.menu.clear()
                when (role) {
                    Role.CUSTOMER -> tabs.inflateMenu(R.menu.navigation_user)
                    Role.STAFF -> tabs.inflateMenu(R.menu.navigation_staff)
                    null -> Unit
                }
                menuRole = role
            }
            tabs.menu.findItem(destination.id)?.isChecked = true
        }
    }

    fun replaceSession(destination: Int) {
        nav.navigate(destination, null, NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build())
    }

    fun openTab(destination: Int) {
        val start = when (viewModel.account?.role) {
            Role.CUSTOMER -> R.id.home
            Role.STAFF -> R.id.staff_queues
            null -> return
        }
        if (nav.currentDestination?.id == destination) return
        nav.navigate(destination, null, NavOptions.Builder()
            .setPopUpTo(start, false)
            .setLaunchSingleTop(true)
            .build())
    }

    fun openService(destination: Int, id: String) {
        nav.navigate(destination, bundleOf("serviceId" to id))
    }

    private companion object {
        val authScreens = setOf(R.id.login, R.id.register)
        val userTabs = setOf(R.id.home, R.id.token, R.id.profile)
        val staffTabs = setOf(R.id.staff_queues, R.id.staff_profile)
        val detailScreens = setOf(R.id.register, R.id.service_detail, R.id.staff_queue)
    }
}
