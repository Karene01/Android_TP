package com.app.todotahiana

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.app.todotahiana.detail.DetailFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null &&
            intent?.action == Intent.ACTION_SEND &&
            intent.type == "text/plain"
        ) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                supportFragmentManager.commit {
                    replace(
                        R.id.fragment_container,
                        DetailFragment(initialDescription = sharedText)
                    )
                    addToBackStack(null)
                }
            }
        }
    }
}