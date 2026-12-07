package com.example.individualproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var reviewAdapter: ReviewAdapter
    private lateinit var session: SessionManager
    private lateinit var database: CinemaDB

    private lateinit var nameText: TextView
    private lateinit var avatarLetter: TextView
    private lateinit var nicknameInput: EditText
    private lateinit var nicknameEditor: View
    private lateinit var editNicknameButton: MaterialButton
    private lateinit var reviewsCount: TextView
    private lateinit var emptyReviews: TextView

    private var currentNickname = "Киноман"
    private var userId = -1

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())
        database = CinemaDB.getDatabase(requireContext())
        userId = session.getUserId()

        if (userId == -1) {
            goToAuth()
            return
        }

        nameText = view.findViewById(R.id.profile_name)
        avatarLetter = view.findViewById(R.id.profile_avatar_letter)
        nicknameInput = view.findViewById(R.id.nickname_input)
        nicknameEditor = view.findViewById(R.id.nickname_editor)
        editNicknameButton = view.findViewById(R.id.edit_nickname_button)
        reviewsCount = view.findViewById(R.id.reviews_count)
        emptyReviews = view.findViewById(R.id.empty_reviews)

        val recyclerView =
            view.findViewById<RecyclerView>(R.id.reviews_recycler)

        reviewAdapter = ReviewAdapter(emptyList())

        recyclerView.adapter = reviewAdapter

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        loadUser()
        observeReviews()

        editNicknameButton.setOnClickListener {
            openNicknameEditor()
        }

        view.findViewById<MaterialButton>(R.id.save_nickname_button)
            .setOnClickListener {
                saveNickname()
            }

        view.findViewById<MaterialButton>(R.id.cancel_nickname_button)
            .setOnClickListener {
                closeNicknameEditor()
            }
    }

    private fun loadUser() {

        viewLifecycleOwner.lifecycleScope.launch {

            val user = database.userDao().getById(userId)

            if (user == null) {
                session.clear()
                goToAuth()
                return@launch
            }

            currentNickname = user.nickname
            updateHeader(user.nickname)
        }
    }

    private fun observeReviews() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                database.reviewDao()
                    .getReviewsForUser(userId)
                    .collect { reviews ->

                        reviewAdapter.updateReviews(reviews)

                        reviewsCount.text = "Отзывов: ${reviews.size}"

                        emptyReviews.visibility =
                            if (reviews.isEmpty()) View.VISIBLE
                            else View.GONE
                    }
            }
        }
    }

    private fun updateHeader(nickname: String) {
        nameText.text = nickname

        avatarLetter.text =
            nickname.firstOrNull()?.uppercase() ?: "К"
    }

    private fun openNicknameEditor() {
        nicknameInput.setText(currentNickname)
        nicknameInput.setSelection(currentNickname.length)

        nameText.visibility = View.GONE
        editNicknameButton.visibility = View.GONE
        nicknameEditor.visibility = View.VISIBLE

        nicknameInput.requestFocus()
        showKeyboard()
    }

    private fun closeNicknameEditor() {
        nicknameEditor.visibility = View.GONE
        nameText.visibility = View.VISIBLE
        editNicknameButton.visibility = View.VISIBLE

        hideKeyboard()
    }

    private fun saveNickname() {

        val newNickname = nicknameInput.text.toString().trim()

        if (newNickname.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Никнейм не может быть пустым",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            database.userDao().updateNickname(userId, newNickname)

            currentNickname = newNickname

            updateHeader(newNickname)
            closeNicknameEditor()

            Toast.makeText(
                requireContext(),
                "Никнейм сохранён",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun goToAuth() {
        val context = context ?: return

        val intent = Intent(context, AuthActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        activity?.finish()
    }

    private fun showKeyboard() {
        val manager = requireContext()
            .getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as InputMethodManager

        manager.showSoftInput(nicknameInput, 0)
    }

    private fun hideKeyboard() {
        val manager = requireContext()
            .getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as InputMethodManager

        manager.hideSoftInputFromWindow(
            nicknameInput.windowToken,
            0
        )
    }
}
