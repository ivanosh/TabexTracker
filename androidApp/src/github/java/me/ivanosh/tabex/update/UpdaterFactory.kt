package me.ivanosh.tabex.update

import android.app.Application

fun createUpdater(app: Application): AppUpdater? = GithubUpdater(app)
