package com.example.individualproject

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private lateinit var session: SessionManager
    private lateinit var database: CinemaDB

    private lateinit var avatarLetter: TextView
    private lateinit var nameText: TextView
    private lateinit var loginText: TextView
    private lateinit var emailText: TextView

    private var userId = -1
    private var currentLogin = ""
    private var currentEmail = ""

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

        avatarLetter =
            view.findViewById(R.id.settings_avatar_letter)

        nameText =
            view.findViewById(R.id.settings_name)

        loginText =
            view.findViewById(R.id.settings_login)

        emailText =
            view.findViewById(R.id.settings_email)

        refreshAccount()

        view.findViewById<MaterialButton>(R.id.change_login_button)
            .setOnClickListener {
                showChangeLoginDialog()
            }

        view.findViewById<MaterialButton>(R.id.change_email_button)
            .setOnClickListener {
                showChangeEmailDialog()
            }

        view.findViewById<MaterialButton>(R.id.change_password_button)
            .setOnClickListener {
                showChangePasswordDialog()
            }

        view.findViewById<MaterialButton>(R.id.logout_button)
            .setOnClickListener {

                session.clear()

                val intent = Intent(
                    requireContext(),
                    AuthActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                activity?.finish()
            }
    }

    private fun refreshAccount() {

        viewLifecycleOwner.lifecycleScope.launch {

            val user = database.userDao().getById(userId) ?: return@launch

            currentLogin = user.login
            currentEmail = user.email

            nameText.text = user.nickname
            loginText.text = "Логин: ${user.login}"
            emailText.text = "Почта: ${user.email}"
            avatarLetter.text =
                user.nickname.firstOrNull()?.uppercase() ?: "?"
        }
    }

    private fun showChangeLoginDialog() {

        val input = makeInput("Новый логин")
        input.setText(currentLogin)
        input.setSelection(input.text.length)

        val container = dialogContainer()
        container.addView(input)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Изменить логин")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val newLogin = input.text.toString().trim()

                    when {
                        newLogin.isEmpty() -> toast("Логин не может быть пустым")
                        newLogin.contains(Regex("\\s")) ->
                            toast("Логин не должен содержать пробелы")
                        else -> viewLifecycleOwner.lifecycleScope.launch {

                            val existing =
                                database.userDao().findByLogin(newLogin)

                            if (existing != null && existing.id != userId) {
                                toast("Этот логин уже занят")
                                return@launch
                            }

                            database.userDao()
                                .updateLogin(userId, newLogin)

                            refreshAccount()
                            toast("Логин обновлён")
                            dialog.dismiss()
                        }
                    }
                }
        }

        dialog.show()
    }

    private fun showChangeEmailDialog() {

        val input = makeInput("Новая почта")
        input.inputType =
            InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        input.setText(currentEmail)
        input.setSelection(input.text.length)

        val container = dialogContainer()
        container.addView(input)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Изменить почту")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val newEmail = input.text.toString().trim()

                    when {
                        newEmail.isEmpty() -> toast("Почта не может быть пустой")
                        !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches() ->
                            toast("Введите корректный адрес почты")
                        else -> viewLifecycleOwner.lifecycleScope.launch {

                            val existing =
                                database.userDao().findByEmail(newEmail)

                            if (existing != null && existing.id != userId) {
                                toast("Эта почта уже используется")
                                return@launch
                            }

                            database.userDao()
                                .updateEmail(userId, newEmail)

                            refreshAccount()
                            toast("Почта обновлена")
                            dialog.dismiss()
                        }
                    }
                }
        }

        dialog.show()
    }

    private fun showChangePasswordDialog() {

        val oldPassword = makeInput("Текущий пароль", isPassword = true)
        val newPassword = makeInput("Новый пароль", isPassword = true)
        val repeatPassword = makeInput("Повторите новый пароль", isPassword = true)

        val container = dialogContainer()
        container.addView(oldPassword)
        container.addView(newPassword)
        container.addView(repeatPassword)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Изменить пароль")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val oldValue = oldPassword.text.toString()
                    val newValue = newPassword.text.toString()
                    val repeatValue = repeatPassword.text.toString()

                    when {
                        oldValue.isEmpty() || newValue.isEmpty() ->
                            toast("Заполните все поля")
                        newValue.length < 6 ->
                            toast("Новый пароль должен быть не короче 6 символов")
                        newValue != repeatValue ->
                            toast("Новые пароли не совпадают")
                        else -> viewLifecycleOwner.lifecycleScope.launch {

                            val user =
                                database.userDao().getById(userId)

                            if (user == null) {
                                toast("Пользователь не найден")
                                return@launch
                            }

                            if (user.password != oldValue) {
                                toast("Текущий пароль неверный")
                                return@launch
                            }

                            database.userDao()
                                .updatePassword(userId, newValue)

                            toast("Пароль обновлён")
                            dialog.dismiss()
                        }
                    }
                }
        }

        dialog.show()
    }

    private fun makeInput(
        hint: String,
        isPassword: Boolean = false
    ): EditText {

        return EditText(requireContext()).apply {

            this.hint = hint

            inputType =
                if (isPassword) {
                    InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_VARIATION_PASSWORD
                } else {
                    InputType.TYPE_CLASS_TEXT
                }

            setSingleLine()

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(8)
            }
        }
    }

    private fun dialogContainer(): LinearLayout {

        return LinearLayout(requireContext()).apply {

            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT)
            .show()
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
}
