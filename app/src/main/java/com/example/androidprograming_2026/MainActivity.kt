package com.example.androidprograming_2026

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.androidprograming_2026.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val newsBoard1 = binding.noticeBoard1
        val newsBoard2 = binding.noticeBoard2

        val boardData1 = listOf(
            getString(R.string.board_1_news_title_1),
            getString(R.string.board_1_news_title_2),
            getString(R.string.board_1_news_title_3),
            getString(R.string.board_1_news_title_4),
            getString(R.string.board_1_news_title_5),
            getString(R.string.board_1_news_title_6))
        newsBoard1.setNewsData(boardData1, getString(R.string.board_1_main_title))

        val newsClickListener = object : NoticeBoardView.OnNewsClickListener {
            override fun onNewsClick(view: View, index: Int, title: String) {
                showModal(view, index, title)
            }
        }

        newsBoard1.setOnNewsClickListener(newsClickListener)
        newsBoard2.setOnNewsClickListener(newsClickListener)
    }

    private fun showModal(view: View, index: Int, title: String) {
        val builder = android.app.AlertDialog.Builder(this)

        builder.setTitle(title)
            .setMessage(getString(R.string.modal_message, index, view.id))
            .setPositiveButton(getString(R.string.modal_ok_button_text)) { dialog, _ ->
                dialog.dismiss()
            }

        builder.show()
    }
}