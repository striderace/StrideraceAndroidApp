package com.walkearn.di.module

import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.os.Build
import com.rktech.s3manager.S3Manager
import com.rktech.s3manager.model.S3Config
import com.walkearn.core.AppSession
import com.walkearn.core.Session
import com.walkearn.di.DiConstants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.util.*
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApplicationModule {

    @Provides
    @Named(DiConstants.CACHE)
    internal fun provideCacheDir(application: Application): File {
        return application.cacheDir
    }

    @Provides
    @Singleton
    internal fun provideResources(application: Application): Resources {
        return application.resources
    }

    @Provides
    @Singleton
    internal fun provideCurrentLocale(resources: Resources): Locale {
        val locale: Locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            resources.configuration.locales.get(0)
        } else {
            resources.configuration.locale
        }

        return locale
    }

    @Provides
    @Singleton
    internal fun provideApplicationContext(@ApplicationContext applicationContext: Context): Context {
        return applicationContext
    }

    @Provides
    @Singleton
    @Named(DiConstants.API_KEY)
    internal fun provideApiKey(): String {
        return "walknearn"
    }

    @Provides
    @Singleton
    internal fun provideSession(session: AppSession): Session = session

    @Provides
    @Singleton
    @Named(DiConstants.AES_KEY)
    internal fun provideAESKey(): String {
        return "xDzIhX1eo7sune1aukb9BrtyMpqwsd2h"
    }

    @Provides
    @Singleton
    internal fun provideS3Manager(context: Context, session: Session): S3Manager {
        val s3Manager = S3Manager(context)
        session.s3Credentials?.let {
            s3Manager.setCredentials(
                S3Config(
                    accessKey = it.awsAccessKeyId,
                    secretKey = it.awsSecretKeyId,
                    region = it.awsRegion,
                    bucket = it.awsBucketName
                )
            )
        }

        return s3Manager
    }
}