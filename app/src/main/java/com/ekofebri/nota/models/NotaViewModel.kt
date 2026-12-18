package com.ekofebri.nota.models

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ekofebri.nota.service.NotificationActionService
import com.ekofebri.nota.utils.AppUpdateInfo
import com.ekofebri.nota.utils.BackupContainer
import com.ekofebri.nota.utils.DownloadedWebFont
import com.ekofebri.nota.utils.FontDownloadState
import com.ekofebri.nota.utils.FontManager
import com.ekofebri.nota.utils.NotaCategoryEngine
import com.ekofebri.nota.utils.NotaDateUtils
import com.ekofebri.nota.utils.UpdateDownloadState
import com.ekofebri.nota.utils.UpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "notas")
data class NotaEntity(
    @PrimaryKey val id: String,
    val referenceCode: String,
    val customerName: String,
    val phoneNumber: String,
    val address: String,
    val customerLabel: String,
    val date: String,
    val total: String,
    val status: String,
    val subtotal: Long,
    val taxPercent: Double,
    val discount: Long,
    val shippingCost: Long,
    val deposit: Long,
    val paymentMethod: String,
    val notes: String,
    val itemsJson: String,
    val isPickedUp: Boolean = false,
    val category: String = ""
)

@Dao
interface NotaDao {
    @Query("SELECT * FROM notas ORDER BY id DESC")
    fun getAllNotas(): kotlinx.coroutines.flow.Flow<List<NotaEntity>>

    @Query("SELECT * FROM notas ORDER BY id DESC")
    suspend fun getAllNotasDirect(): List<NotaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNota(nota: NotaEntity)

    @Query("DELETE FROM notas WHERE id = :id")
    suspend fun deleteNota(id: String)

    @Query("UPDATE notas SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE notas SET itemsJson = :itemsJson WHERE id = :id")
    suspend fun updateItemsJson(id: String, itemsJson: String)

    @Query("UPDATE notas SET isPickedUp = :isPickedUp WHERE id = :id")
    suspend fun updatePickedUp(id: String, isPickedUp: Boolean)

    @Query("UPDATE notas SET category = :category WHERE id = :id")
    suspend fun updateCategory(id: String, category: String)

    @Query("DELETE FROM notas")
    suspend fun deleteAll()
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val price: Long = 0L,
    val unit: String = "Pcs",
    val category: String = "",
    val code: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun getAllProducts(): kotlinx.coroutines.flow.Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllProductsDirect(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)

    @Query("DELETE FROM products")
    suspend fun deleteAll()
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phoneNumber: String = "",
    val address: String = "",
    val label: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    fun getAllCustomers(): kotlinx.coroutines.flow.Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllCustomersDirect(): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(customers: List<CustomerEntity>)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomer(id: String)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()
}

@Database(entities = [NotaEntity::class, ProductEntity::class, CustomerEntity::class], version = 5, exportSchema = false)
abstract class NotaDatabase : RoomDatabase() {
    abstract fun notaDao(): NotaDao
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao

    companion object {
        @Volatile
        private var INSTANCE: NotaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notas ADD COLUMN isPickedUp INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS products (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        price INTEGER NOT NULL DEFAULT 0,
                        unit TEXT NOT NULL DEFAULT 'Pcs',
                        category TEXT NOT NULL DEFAULT '',
                        code TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS customers (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        phoneNumber TEXT NOT NULL DEFAULT '',
                        address TEXT NOT NULL DEFAULT '',
                        label TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notas ADD COLUMN category TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): NotaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NotaDatabase::class.java,
                    "nota_database"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class NotaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = NotaDatabase.getDatabase(application).notaDao()
    private val productDao = NotaDatabase.getDatabase(application).productDao()
    private val customerDao = NotaDatabase.getDatabase(application).customerDao()
    private val prefs = application.getSharedPreferences("nota_pro_prefs", Context.MODE_PRIVATE)
    private val jsonFormat = Json { ignoreUnknownKeys = true }

    val products: StateFlow<List<Product>> = productDao.getAllProducts()
        .map { entities ->
            entities.map { entity ->
                Product(
                    id = entity.id,
                    name = entity.name,
                    price = entity.price,
                    unit = entity.unit,
                    category = entity.category,
                    code = entity.code,
                    createdAt = entity.createdAt
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = customerDao.getAllCustomers()
        .map { entities ->
            entities.map { entity ->
                Customer(
                    id = entity.id,
                    name = entity.name,
                    phoneNumber = entity.phoneNumber,
                    address = entity.address,
                    label = entity.label,
                    createdAt = entity.createdAt
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notas: StateFlow<List<Nota>> = dao.getAllNotas()
        .map { entities ->
            entities.map { entity ->
                val items = try {
                    jsonFormat.decodeFromString<List<NotaItemInput>>(entity.itemsJson)
                } catch (e: Exception) {
                    emptyList()
                }
                Nota(
                    id = entity.id,
                    referenceCode = entity.referenceCode,
                    customerName = entity.customerName,
                    phoneNumber = entity.phoneNumber,
                    address = entity.address,
                    customerLabel = entity.customerLabel,
                    date = entity.date,
                    total = entity.total,
                    status = normalizeNotaStatus(entity.status),
                    subtotal = entity.subtotal,
                    taxPercent = entity.taxPercent,
                    discount = entity.discount,
                    shippingCost = entity.shippingCost,
                    deposit = entity.deposit,
                    paymentMethod = normalizePaymentMethod(entity.paymentMethod),
                    notes = entity.notes,
                    items = items,
                    isPickedUp = entity.isPickedUp,
                    category = entity.category.trim()
                )
            }.sortedWith(
                compareByDescending<Nota> { nota ->
                    val timestamp = nota.id.removePrefix("NOTA_").toLongOrNull()
                    if (timestamp != null) timestamp
                    else NotaDateUtils.parseDateStringToMillis(nota.date) ?: 0L
                }.thenByDescending { it.id }
            )
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _businessProfile = MutableStateFlow(loadProfile())
    val businessProfile: StateFlow<BusinessProfile> = _businessProfile

    private val _invoiceConfig = MutableStateFlow(loadConfig())
    val invoiceConfig: StateFlow<InvoiceConfig> = _invoiceConfig

    private val _deletedUnits = MutableStateFlow(loadDeletedUnits())
    val deletedUnits: StateFlow<Set<String>> = _deletedUnits

    val currentAppVersion: String = try {
        val pInfo = application.packageManager.getPackageInfo(application.packageName, 0)
        pInfo.versionName ?: "1.9.22"
    } catch (e: Exception) {
        "1.9.22"
    }

    private val _githubRepo = MutableStateFlow(
        prefs.getString("github_repo", "ekofebri01/nota").let {
            if (it.isNullOrBlank()) "ekofebri01/nota" else it
        }
    )
    val githubRepo: StateFlow<String> = _githubRepo

    private val _autoCheckUpdate = MutableStateFlow(prefs.getBoolean("auto_check_update", false))
    val autoCheckUpdate: StateFlow<Boolean> = _autoCheckUpdate

    private val _defaultDateFilter = MutableStateFlow(
        prefs.getString("default_date_filter", "All Time").let { saved ->
            if (saved in listOf("Harian", "Bulanan", "Tahunan", "All Time")) saved!! else "All Time"
        }
    )
    val defaultDateFilter: StateFlow<String> = _defaultDateFilter

    private val _updateInfo = MutableStateFlow<AppUpdateInfo?>(null)
    val updateInfo: StateFlow<AppUpdateInfo?> = _updateInfo

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate

    private val _updateDialogDismissed = MutableStateFlow(false)
    val updateDialogDismissed: StateFlow<Boolean> = _updateDialogDismissed

    private val _updateBannerDismissed = MutableStateFlow(false)
    val updateBannerDismissed: StateFlow<Boolean> = _updateBannerDismissed

    private val _updateDownloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateDownloadState: StateFlow<UpdateDownloadState> = _updateDownloadState

    private val _quickNotificationEnabled = MutableStateFlow(
        NotificationActionService.isEnabledInPrefs(application) &&
            NotificationActionService.hasNotificationPermission(application)
    )
    val quickNotificationEnabled: StateFlow<Boolean> = _quickNotificationEnabled

    private val _downloadedFonts = MutableStateFlow(loadDownloadedFonts(application))
    val downloadedFonts: StateFlow<List<DownloadedWebFont>> = _downloadedFonts

    private val _selectedFontId = MutableStateFlow(loadSelectedFontId(application, _downloadedFonts.value))
    val selectedFontId: StateFlow<String> = _selectedFontId

    private val _fontDownloadState = MutableStateFlow<FontDownloadState>(FontDownloadState.Idle)
    val fontDownloadState: StateFlow<FontDownloadState> = _fontDownloadState

    private val _categoryRules = MutableStateFlow(loadCategoryRules())
    val categoryRules: StateFlow<List<NotaCategoryRule>> = _categoryRules

    private var downloadJob: Job? = null
    private val autoBackupMutex = Mutex()
    private var autoBackupDebounceJob: Job? = null
    private val backupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun scheduleAutoBackup(showToast: Boolean = false, delayMs: Long = 2000L) {
        autoBackupDebounceJob?.cancel()
        autoBackupDebounceJob = backupScope.launch {
            delay(delayMs)
            performAutoBackup(showToast = showToast)
        }
    }

    init {
        if (_quickNotificationEnabled.value) {
            NotificationActionService.startShow(application)
        }
        viewModelScope.launch(Dispatchers.IO) {
            // Tunggu sejenak agar frame awal & daftar nota tampil mulus terlebih dahulu
            delay(1200)
            UpdateManager.cleanupOldApks(application)
            // Otomatis sinkronisasi kontak pelanggan dari riwayat nota ke database jika belum ada
            val syncedCustomers = try {
                autoSyncCustomersFromNotasInternal()
            } catch (e: Exception) {
                0 to 0
            }
            // Otomatis klasifikasikan kategori nota lama yang masih kosong & sinkronkan kategori Master Produk
            val categorizedCount = try {
                backfillNotaCategoriesInternal(onlyEmpty = true)
            } catch (e: Exception) {
                0
            }
            val syncedProductsCount = try {
                syncProductCategoriesInternal(_categoryRules.value)
            } catch (e: Exception) {
                0
            }
            // Lakukan auto backup saat startup hanya jika ada perubahan data atau file ZIP belum tersedia
            val backupZipFile = File(application.filesDir, "backups/NotaKasir/nota_backup.zip")
            val hasChanges = (syncedCustomers.first + syncedCustomers.second) > 0 ||
                categorizedCount > 0 ||
                syncedProductsCount > 0
            if (hasChanges || (!backupZipFile.exists() && dao.getAllNotasDirect().isNotEmpty())) {
                scheduleAutoBackup(showToast = false, delayMs = 2000L)
            }
        }
    }

    fun setGithubRepo(repo: String) {
        val clean = repo.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removeSuffix("/")
        _githubRepo.value = clean
        prefs.edit().putString("github_repo", clean).apply()
    }

    fun setAutoCheckUpdate(enabled: Boolean) {
        _autoCheckUpdate.value = enabled
        prefs.edit().putBoolean("auto_check_update", enabled).apply()
    }

    fun setDefaultDateFilter(filter: String) {
        val valid = if (filter in listOf("Harian", "Bulanan", "Tahunan", "All Time")) filter else "All Time"
        _defaultDateFilter.value = valid
        prefs.edit().putString("default_date_filter", valid).apply()
    }

    fun setQuickNotificationEnabled(enabled: Boolean) {
        val app = getApplication<Application>()
        if (enabled && !NotificationActionService.hasNotificationPermission(app)) {
            _quickNotificationEnabled.value = false
            NotificationActionService.setEnabledInPrefs(app, false)
            return
        }
        _quickNotificationEnabled.value = enabled
        if (enabled) {
            NotificationActionService.startShow(app)
        } else {
            NotificationActionService.startHide(app)
        }
    }

    fun syncQuickNotificationState() {
        val app = getApplication<Application>()
        val active = NotificationActionService.isEnabledInPrefs(app) &&
            NotificationActionService.hasNotificationPermission(app)
        _quickNotificationEnabled.value = active
        if (active) {
            NotificationActionService.startShow(app)
        }
    }

    fun selectFont(fontId: String) {
        _selectedFontId.value = fontId
        prefs.edit().putString("selected_app_font_id", fontId).apply()
    }

    fun clearFontDownloadState() {
        _fontDownloadState.value = FontDownloadState.Idle
    }

    fun downloadFontFromWeb(queryOrUrl: String, customName: String = "") {
        if (_fontDownloadState.value is FontDownloadState.Downloading) return
        val label = customName.trim().ifBlank { queryOrUrl.trim() }
        viewModelScope.launch {
            _fontDownloadState.value = FontDownloadState.Downloading(label)
            val app = getApplication<Application>()
            val result = FontManager.downloadFontFromWeb(app, queryOrUrl, customName)
            result.onSuccess { downloaded ->
                val updatedList = (_downloadedFonts.value.filterNot { it.id == downloaded.id } + downloaded)
                    .sortedByDescending { it.downloadedAt }
                _downloadedFonts.value = updatedList
                saveDownloadedFonts(updatedList)
                selectFont(downloaded.id)
                _fontDownloadState.value = FontDownloadState.Success(downloaded)
            }.onFailure { err ->
                _fontDownloadState.value = FontDownloadState.Error(
                    err.localizedMessage ?: "Gagal mengunduh font dari web."
                )
            }
        }
    }

    fun deleteDownloadedFont(fontId: String) {
        val app = getApplication<Application>()
        val target = _downloadedFonts.value.find { it.id == fontId } ?: return
        FontManager.deleteFontFile(app, target)
        val updated = _downloadedFonts.value.filterNot { it.id == fontId }
        _downloadedFonts.value = updated
        saveDownloadedFonts(updated)
        if (_selectedFontId.value == fontId) {
            selectFont(FontManager.DEFAULT_FONT_ID)
        }
    }

    private fun loadDownloadedFonts(app: Application): List<DownloadedWebFont> {
        val raw = prefs.getString("downloaded_web_fonts_json", null) ?: return emptyList()
        return try {
            jsonFormat.decodeFromString<List<DownloadedWebFont>>(raw).filter { font ->
                val file = File(FontManager.getFontsDir(app), font.fileName)
                file.exists() && file.length() > 1024L
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveDownloadedFonts(list: List<DownloadedWebFont>) {
        try {
            prefs.edit().putString("downloaded_web_fonts_json", jsonFormat.encodeToString(list)).apply()
        } catch (_: Exception) {
            // ignore
        }
    }

    private fun loadSelectedFontId(app: Application, downloaded: List<DownloadedWebFont>): String {
        val saved = prefs.getString("selected_app_font_id", FontManager.DEFAULT_FONT_ID)
            ?: FontManager.DEFAULT_FONT_ID
        val isBuiltIn = FontManager.builtInFonts.any { it.id == saved }
        val isDownloaded = downloaded.any { it.id == saved } &&
            File(FontManager.getFontsDir(app), downloaded.first { it.id == saved }.fileName).exists()
        return if (isBuiltIn || isDownloaded) saved else FontManager.DEFAULT_FONT_ID
    }

    private fun loadCategoryRules(): List<NotaCategoryRule> {
        val raw = prefs.getString("nota_category_rules_json", null)
        val parsed = if (!raw.isNullOrBlank()) {
            try {
                jsonFormat.decodeFromString<List<NotaCategoryRule>>(raw)
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
        val cleaned = if (parsed.isNotEmpty()) {
            parsed.map { rule ->
                if (rule.isDefaultFallback && rule.id == "rule_umum") {
                    val nonLegacy = rule.keywords.filterNot {
                        it.trim().lowercase() in NotaCategoryEngine.LEGACY_UMUM_KEYWORDS
                    }
                    if (nonLegacy.size != rule.keywords.size) {
                        rule.copy(keywords = nonLegacy)
                    } else {
                        rule
                    }
                } else {
                    rule
                }
            }
        } else {
            NotaCategoryEngine.defaultRules()
        }
        val withFallback = if (cleaned.any { it.isDefaultFallback }) {
            cleaned
        } else {
            cleaned + NotaCategoryEngine.defaultRules().last()
        }
        return NotaCategoryEngine.sortedRules(withFallback)
    }

    private fun saveCategoryRulesInternal(rules: List<NotaCategoryRule>) {
        val sorted = NotaCategoryEngine.sortedRules(rules)
        _categoryRules.value = sorted
        try {
            prefs.edit().putString("nota_category_rules_json", jsonFormat.encodeToString(sorted)).apply()
        } catch (_: Exception) {
            // ignore
        }
    }

    fun saveCategoryRule(rule: NotaCategoryRule) {
        val cleanName = rule.categoryName.trim()
        if (cleanName.isBlank()) return
        val cleanKeywords = rule.keywords
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

        val current = _categoryRules.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == rule.id }
        val sanitized = rule.copy(
            id = rule.id.ifBlank { "rule_${System.currentTimeMillis()}" },
            categoryName = cleanName,
            keywords = cleanKeywords
        )
        if (existingIdx >= 0) {
            current[existingIdx] = sanitized
        } else {
            val dupIdx = current.indexOfFirst { it.categoryName.equals(cleanName, ignoreCase = true) }
            if (dupIdx >= 0) {
                val mergedKw = (current[dupIdx].keywords + cleanKeywords).distinctBy { it.lowercase() }
                current[dupIdx] = current[dupIdx].copy(
                    categoryName = cleanName,
                    keywords = mergedKw,
                    priority = sanitized.priority
                )
            } else {
                current.add(sanitized)
            }
        }
        saveCategoryRulesInternal(current)
        viewModelScope.launch(Dispatchers.IO) {
            syncProductCategoriesInternal(_categoryRules.value)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun deleteCategoryRule(ruleId: String) {
        val target = _categoryRules.value.find { it.id == ruleId } ?: return
        if (target.isDefaultFallback) return
        val updated = _categoryRules.value.filterNot { it.id == ruleId }
        saveCategoryRulesInternal(updated)
        viewModelScope.launch(Dispatchers.IO) {
            syncProductCategoriesInternal(_categoryRules.value)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun resetDefaultCategoryRules() {
        saveCategoryRulesInternal(NotaCategoryEngine.defaultRules())
        viewModelScope.launch(Dispatchers.IO) {
            syncProductCategoriesInternal(_categoryRules.value)
            scheduleAutoBackup(showToast = false)
        }
    }

    private suspend fun syncProductCategoriesInternal(rules: List<NotaCategoryRule>): Int {
        val allProducts = productDao.getAllProductsDirect()
        if (allProducts.isEmpty()) return 0
        val sortedRules = NotaCategoryEngine.sortedRules(rules)
        val fallbackCat = NotaCategoryEngine.getFallbackCategory(sortedRules)
        val canonicalMap = NotaCategoryEngine.buildCanonicalCategoryMap(sortedRules)
        val updatedProducts = mutableListOf<ProductEntity>()
        for (entity in allProducts) {
            val resolvedCat = NotaCategoryEngine.resolveItemCategory(
                itemName = entity.name,
                sortedRules = sortedRules,
                fallbackCategory = fallbackCat,
                canonicalCategoryMap = canonicalMap
            )
            if (resolvedCat != entity.category.trim()) {
                updatedProducts.add(entity.copy(category = resolvedCat))
            }
        }
        if (updatedProducts.isNotEmpty()) {
            productDao.insertProducts(updatedProducts)
        }
        return updatedProducts.size
    }

    private suspend fun backfillNotaCategoriesInternal(onlyEmpty: Boolean): Int {
        val allNotas = dao.getAllNotasDirect()
        if (allNotas.isEmpty()) return 0
        val currentProducts = productDao.getAllProductsDirect().map {
            Product(
                id = it.id,
                name = it.name,
                price = it.price,
                unit = it.unit,
                category = it.category,
                code = it.code,
                createdAt = it.createdAt
            )
        }
        val activeRules = _categoryRules.value
        var updatedCount = 0
        for (entity in allNotas) {
            if (onlyEmpty && entity.category.isNotBlank()) continue
            val items = try {
                jsonFormat.decodeFromString<List<NotaItemInput>>(entity.itemsJson)
            } catch (_: Exception) {
                emptyList()
            }
            val resolved = NotaCategoryEngine.resolveNotaCategory(items, currentProducts, activeRules)
            if (resolved != entity.category.trim()) {
                dao.updateCategory(entity.id, resolved)
                updatedCount++
            }
        }
        return updatedCount
    }

    fun applyCategoryRulesAndSyncProducts(
        onlyEmpty: Boolean = true,
        onComplete: (updatedNotas: Int, updatedProducts: Int) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedProducts = syncProductCategoriesInternal(_categoryRules.value)
            val updatedNotas = backfillNotaCategoriesInternal(onlyEmpty = onlyEmpty)
            if (updatedNotas > 0 || updatedProducts > 0) {
                scheduleAutoBackup(showToast = false)
            }
            withContext(Dispatchers.Main) {
                onComplete(updatedNotas, updatedProducts)
            }
        }
    }

    fun dismissUpdateDialog() {
        _updateDialogDismissed.value = true
    }

    fun showUpdateDialog() {
        _updateDialogDismissed.value = false
    }

    fun checkForUpdates(manual: Boolean = true, onResult: ((Boolean, String) -> Unit)? = null) {
        if (_isCheckingUpdate.value) return
        val repo = _githubRepo.value.trim().ifBlank { "ekofebri01/nota" }

        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val result = UpdateManager.checkUpdateFromGitHub(repo, currentAppVersion)
            _isCheckingUpdate.value = false

            result.onSuccess { info ->
                _updateInfo.value = info
                if (info.hasUpdate) {
                    _updateDialogDismissed.value = false
                    _updateBannerDismissed.value = false
                    if (manual) {
                        onResult?.invoke(true, "Versi baru tersedia: ${info.latestVersion}")
                    }
                } else {
                    if (manual) {
                        onResult?.invoke(false, "Aplikasi sudah menggunakan versi terbaru (${info.currentVersion})")
                    }
                }
            }.onFailure { error ->
                if (manual) {
                    onResult?.invoke(false, error.localizedMessage ?: "Gagal memeriksa pembaruan.")
                }
            }
        }
    }

    fun startInAppUpdateDownload(updateInfo: AppUpdateInfo) {
        val downloadUrl = updateInfo.apkDownloadUrl
        if (downloadUrl.isNullOrBlank()) {
            _updateDownloadState.value = UpdateDownloadState.Error("URL unduhan APK tidak tersedia pada rilis ini.")
            return
        }

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _updateDownloadState.value = UpdateDownloadState.Downloading(
                progress = 0,
                downloadedBytes = 0L,
                totalBytes = updateInfo.apkSize
            )
            val app = getApplication<Application>()
            val fileName = updateInfo.apkFileName ?: "NotaKasirPro-${updateInfo.latestVersion}.apk"
            val result = UpdateManager.downloadApkToInternalStorage(
                context = app,
                downloadUrl = downloadUrl,
                fileName = fileName,
                expectedSize = updateInfo.apkSize,
                onProgress = { progress, downloaded, total ->
                    _updateDownloadState.value = UpdateDownloadState.Downloading(
                        progress = progress,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
            )
            result.onSuccess { file ->
                _updateDownloadState.value = UpdateDownloadState.Downloaded(file)
            }.onFailure { error ->
                _updateDownloadState.value = UpdateDownloadState.Error(
                    error.localizedMessage ?: "Gagal mengunduh file pembaruan."
                )
            }
        }
    }

    fun cancelInAppUpdateDownload() {
        downloadJob?.cancel()
        downloadJob = null
        UpdateManager.cleanupOldApks(getApplication())
        _updateDownloadState.value = UpdateDownloadState.Idle
    }

    fun installDownloadedApk(context: Context, file: File) {
        if (!file.exists()) {
            _updateDownloadState.value = UpdateDownloadState.Error("File APK tidak ditemukan. Silakan unduh ulang.")
            return
        }
        val launched = UpdateManager.installApk(context, file)
        if (launched) {
            _updateDownloadState.value = UpdateDownloadState.Installing(file)
        } else {
            _updateDownloadState.value = UpdateDownloadState.Error("Gagal membuka pemasang aplikasi.")
        }
    }

    fun dismissAndCleanupUpdate() {
        if (_updateDownloadState.value !is UpdateDownloadState.Downloading) {
            UpdateManager.cleanupOldApks(getApplication())
            _updateDownloadState.value = UpdateDownloadState.Idle
        }
        _updateDialogDismissed.value = true
    }

    fun dismissUpdateBanner() {
        if (_updateDownloadState.value !is UpdateDownloadState.Downloading) {
            UpdateManager.cleanupOldApks(getApplication())
            _updateDownloadState.value = UpdateDownloadState.Idle
        }
        _updateBannerDismissed.value = true
        _updateDialogDismissed.value = true
    }

    fun saveNota(nota: Nota, onSaved: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                val itemsJson = try {
                    jsonFormat.encodeToString(nota.items)
                } catch (e: Exception) {
                    "[]"
                }
                val existingProductsDomain = withContext(Dispatchers.IO) {
                    try {
                        productDao.getAllProductsDirect().map {
                            Product(
                                id = it.id,
                                name = it.name,
                                price = it.price,
                                unit = it.unit,
                                category = it.category,
                                code = it.code,
                                createdAt = it.createdAt
                            )
                        }
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
                val activeRules = _categoryRules.value
                val resolvedCategory = nota.category.trim().ifBlank {
                    NotaCategoryEngine.resolveNotaCategory(nota.items, existingProductsDomain, activeRules)
                }
                val entity = NotaEntity(
                    id = nota.id,
                    referenceCode = nota.referenceCode.ifEmpty { generateRefCode(nota.date) },
                    customerName = nota.customerName,
                    phoneNumber = nota.phoneNumber,
                    address = nota.address,
                    customerLabel = nota.customerLabel,
                    date = nota.date,
                    total = nota.total,
                    status = normalizeNotaStatus(nota.status),
                    subtotal = nota.subtotal,
                    taxPercent = nota.taxPercent,
                    discount = nota.discount,
                    shippingCost = nota.shippingCost,
                    deposit = nota.deposit,
                    paymentMethod = normalizePaymentMethod(nota.paymentMethod),
                    notes = nota.notes,
                    itemsJson = itemsJson,
                    isPickedUp = nota.isPickedUp,
                    category = resolvedCategory
                )
                withContext(Dispatchers.IO) {
                    dao.insertNota(entity)
                }

                // Auto-add products that don't exist yet in master product database
                withContext(Dispatchers.IO) {
                    try {
                        val existingProducts = productDao.getAllProductsDirect()
                        nota.items.forEach { item ->
                            val cleanName = item.name.trim()
                            if (cleanName.isNotBlank()) {
                                val exists = existingProducts.any { it.name.equals(cleanName, ignoreCase = true) }
                                if (!exists) {
                                    val priceVal = item.price.trim().replace(".", "").replace(",", "").toLongOrNull() ?: 0L
                                    val unitVal = item.unit.trim().ifBlank { "Pcs" }
                                    val inferredCat = NotaCategoryEngine.inferProductCategory(
                                        productName = cleanName,
                                        rules = activeRules,
                                        fallback = NotaCategoryEngine.getFallbackCategory(activeRules)
                                    )
                                    val prodId = "PROD_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}"
                                    val code = "PRD-${cleanName.take(3).uppercase()}-${System.currentTimeMillis().toString().takeLast(3)}"
                                    val productEntity = ProductEntity(
                                        id = prodId,
                                        name = cleanName,
                                        price = priceVal,
                                        unit = unitVal,
                                        category = inferredCat,
                                        code = code,
                                        createdAt = System.currentTimeMillis()
                                    )
                                    productDao.insertProduct(productEntity)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // ignore
                    }
                }

                // Auto-add or update customer if not exists or incomplete in customer database
                withContext(Dispatchers.IO) {
                    try {
                        val cleanCustomerName = nota.customerName.trim()
                        val isGeneric = cleanCustomerName.isBlank() || (cleanCustomerName.lowercase() in listOf("umum", "pelanggan umum") && nota.phoneNumber.isBlank() && nota.address.isBlank())
                        if (!isGeneric) {
                            val existingCustomers = customerDao.getAllCustomersDirect()
                            val existingCust = existingCustomers.find { it.name.equals(cleanCustomerName, ignoreCase = true) }
                            if (existingCust == null) {
                                val custId = "CUST_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}"
                                val customerEntity = CustomerEntity(
                                    id = custId,
                                    name = cleanCustomerName,
                                    phoneNumber = nota.phoneNumber.trim(),
                                    address = nota.address.trim(),
                                    label = nota.customerLabel.ifBlank { "Pelanggan Nota" },
                                    createdAt = System.currentTimeMillis()
                                )
                                customerDao.insertCustomer(customerEntity)
                            } else {
                                val shouldUpdatePhone = existingCust.phoneNumber.isBlank() && nota.phoneNumber.isNotBlank()
                                val shouldUpdateAddress = existingCust.address.isBlank() && nota.address.isNotBlank()
                                if (shouldUpdatePhone || shouldUpdateAddress) {
                                    val updatedCust = existingCust.copy(
                                        phoneNumber = if (shouldUpdatePhone) nota.phoneNumber.trim() else existingCust.phoneNumber,
                                        address = if (shouldUpdateAddress) nota.address.trim() else existingCust.address
                                    )
                                    customerDao.insertCustomer(updatedCust)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // ignore
                    }
                }
            }

            scheduleAutoBackup(showToast = true, delayMs = 2000L)
            onSaved?.invoke()
        }
    }

    fun deleteNota(id: String) {
        viewModelScope.launch {
            dao.deleteNota(id)
            scheduleAutoBackup(showToast = true, delayMs = 2000L)
        }
    }

    fun updateNotaStatus(id: String, newStatus: String) {
        viewModelScope.launch {
            val normalized = normalizeNotaStatus(newStatus)
            dao.updateStatus(id, normalized)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun toggleNotaItemDone(notaId: String, itemIndex: Int) {
        viewModelScope.launch {
            val targetNota = notas.value.find { it.id == notaId } ?: return@launch
            if (itemIndex !in targetNota.items.indices) return@launch
            val updatedItems = targetNota.items.mapIndexed { idx, item ->
                if (idx == itemIndex) {
                    val total = item.parsedTotalQty()
                    val nextDone = !item.isFullyDone()
                    item.copy(
                        isDone = nextDone,
                        doneQuantity = if (nextDone) total else 0.0
                    )
                } else {
                    item
                }
            }
            val itemsJson = try {
                jsonFormat.encodeToString(updatedItems)
            } catch (e: Exception) {
                return@launch
            }
            dao.updateItemsJson(notaId, itemsJson)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun setNotaItemDoneQuantity(notaId: String, itemIndex: Int, doneQty: Double) {
        viewModelScope.launch {
            val targetNota = notas.value.find { it.id == notaId } ?: return@launch
            if (itemIndex !in targetNota.items.indices) return@launch
            val updatedItems = targetNota.items.mapIndexed { idx, item ->
                if (idx == itemIndex) {
                    val total = item.parsedTotalQty()
                    val clamped = kotlin.math.round(doneQty.coerceIn(0.0, total) * 100.0) / 100.0
                    val fullyDone = clamped >= total - 1e-6
                    item.copy(
                        isDone = fullyDone,
                        doneQuantity = if (fullyDone) total else clamped
                    )
                } else {
                    item
                }
            }
            val itemsJson = try {
                jsonFormat.encodeToString(updatedItems)
            } catch (e: Exception) {
                return@launch
            }
            dao.updateItemsJson(notaId, itemsJson)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun setAllNotaItemsDone(notaId: String, allDone: Boolean) {
        viewModelScope.launch {
            val targetNota = notas.value.find { it.id == notaId } ?: return@launch
            if (targetNota.items.isEmpty()) return@launch
            val updatedItems = targetNota.items.map { item ->
                val total = item.parsedTotalQty()
                item.copy(
                    isDone = allDone,
                    doneQuantity = if (allDone) total else 0.0
                )
            }
            val itemsJson = try {
                jsonFormat.encodeToString(updatedItems)
            } catch (e: Exception) {
                return@launch
            }
            dao.updateItemsJson(notaId, itemsJson)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun updateNotaPickedUp(notaId: String, isPickedUp: Boolean) {
        viewModelScope.launch {
            dao.updatePickedUp(notaId, isPickedUp)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun updateNotaCategory(notaId: String, newCategory: String) {
        val clean = newCategory.trim().ifBlank { NotaCategoryEngine.getFallbackCategory(_categoryRules.value) }
        viewModelScope.launch {
            dao.updateCategory(notaId, clean)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun saveBusinessProfile(profile: BusinessProfile) {
        _businessProfile.value = profile
        prefs.edit().apply {
            putString("bp_name", profile.name)
            putString("bp_address", profile.address)
            putString("bp_notes", profile.notes)
            putString("bp_logo", profile.logoUri)
            putString("bp_bank_name", profile.bankName)
            putString("bp_bank_acc", profile.bankAccount)
            putString("bp_bank_holder", profile.bankHolder)
            putString("bp_qris", profile.qrisUri)
            putString("bp_ewallet", profile.eWalletInfo)
            apply()
        }
        autoBackupDebounceJob?.cancel()
        backupScope.launch { performAutoBackup(showToast = true) }
    }

    fun saveInvoiceConfig(config: InvoiceConfig) {
        _invoiceConfig.value = config
        prefs.edit().apply {
            putString("cfg_template", config.template)
            putString("cfg_paper", config.paperSize)
            putBoolean("cfg_logo", config.showLogo)
            putBoolean("cfg_footer", config.showFooter)
            putBoolean("cfg_sig", config.showSignature)
            apply()
        }
        autoBackupDebounceJob?.cancel()
        backupScope.launch { performAutoBackup(showToast = true) }
    }

    fun deleteUnit(unit: String) {
        val current = _deletedUnits.value.toMutableSet()
        if (current.add(unit)) {
            _deletedUnits.value = current
            prefs.edit().putStringSet("deleted_units", current).apply()
        }
    }

    fun restoreUnit(unit: String) {
        val current = _deletedUnits.value.toMutableSet()
        if (current.remove(unit)) {
            _deletedUnits.value = current
            prefs.edit().putStringSet("deleted_units", current).apply()
        }
    }

    fun saveProduct(product: Product, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch(Dispatchers.IO) {
            val cleanName = product.name.trim()
            if (cleanName.isBlank()) {
                withContext(Dispatchers.Main) { onResult(false, "Nama produk tidak boleh kosong") }
                return@launch
            }
            val existing = productDao.getAllProductsDirect()
            val duplicate = existing.find { it.name.equals(cleanName, ignoreCase = true) && it.id != product.id }
            if (duplicate != null) {
                withContext(Dispatchers.Main) { onResult(false, "Produk dengan nama '$cleanName' sudah ada di database!") }
                return@launch
            }

            val activeRules = _categoryRules.value
            val resolvedCategory = NotaCategoryEngine.inferProductCategory(
                productName = cleanName,
                rules = activeRules,
                fallback = NotaCategoryEngine.getFallbackCategory(activeRules)
            )
            val id = if (product.id.isBlank()) "PROD_${System.currentTimeMillis()}" else product.id
            val finalCode = if (product.code.isNotBlank()) product.code.trim() else {
                val catPrefix = if (resolvedCategory.isNotBlank()) resolvedCategory.take(3).uppercase() else "PRD"
                val namePrefix = cleanName.take(3).uppercase()
                "$catPrefix-$namePrefix-${System.currentTimeMillis().toString().takeLast(3)}"
            }

            val entity = ProductEntity(
                id = id,
                name = cleanName,
                price = product.price,
                unit = product.unit.trim().ifBlank { "Pcs" },
                category = resolvedCategory,
                code = finalCode,
                createdAt = if (product.createdAt > 0) product.createdAt else System.currentTimeMillis()
            )
            productDao.insertProduct(entity)
            scheduleAutoBackup(showToast = false)
            withContext(Dispatchers.Main) { onResult(true, "Berhasil menyimpan produk") }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            productDao.deleteProduct(productId)
            scheduleAutoBackup(showToast = false)
        }
    }

    fun batchUpdateProducts(productIds: List<String>, newCategory: String?, newUnit: String?, onComplete: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = productDao.getAllProductsDirect()
            var count = 0
            val updatedList = all.map { entity ->
                if (entity.id in productIds) {
                    count++
                    entity.copy(
                        category = if (newCategory != null) newCategory.trim() else entity.category,
                        unit = if (newUnit != null && newUnit.isNotBlank()) newUnit.trim() else entity.unit
                    )
                } else {
                    entity
                }
            }
            if (count > 0) {
                productDao.insertProducts(updatedList)
                scheduleAutoBackup(showToast = false)
            }
            withContext(Dispatchers.Main) {
                onComplete(count)
            }
        }
    }

    fun saveCustomer(customer: Customer, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch(Dispatchers.IO) {
            val cleanName = customer.name.trim()
            if (cleanName.isBlank()) {
                withContext(Dispatchers.Main) { onResult(false, "Nama pelanggan tidak boleh kosong") }
                return@launch
            }
            val existing = customerDao.getAllCustomersDirect()
            val duplicate = existing.find { it.name.equals(cleanName, ignoreCase = true) && it.id != customer.id }
            if (duplicate != null) {
                withContext(Dispatchers.Main) { onResult(false, "Pelanggan dengan nama '$cleanName' sudah ada di database!") }
                return@launch
            }

            val id = if (customer.id.isBlank()) "CUST_${System.currentTimeMillis()}" else customer.id
            val entity = CustomerEntity(
                id = id,
                name = cleanName,
                phoneNumber = customer.phoneNumber.trim(),
                address = customer.address.trim(),
                label = customer.label.trim(),
                createdAt = if (customer.createdAt > 0) customer.createdAt else System.currentTimeMillis()
            )
            customerDao.insertCustomer(entity)
            scheduleAutoBackup(showToast = false)
            withContext(Dispatchers.Main) { onResult(true, "Berhasil menyimpan pelanggan") }
        }
    }

    fun deleteCustomer(customerId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            customerDao.deleteCustomer(customerId)
            scheduleAutoBackup(showToast = false)
        }
    }

    private suspend fun autoSyncCustomersFromNotasInternal(): Pair<Int, Int> {
        val currentNotas = dao.getAllNotasDirect()
        val existingCustomers = customerDao.getAllCustomersDirect().toMutableList()
        val newEntities = mutableListOf<CustomerEntity>()
        var updatedCount = 0

        currentNotas.forEach { entity ->
            val cleanName = entity.customerName.trim()
            val isGeneric = cleanName.isBlank() || (cleanName.lowercase() in listOf("umum", "pelanggan umum") && entity.phoneNumber.isBlank() && entity.address.isBlank())
            if (!isGeneric) {
                val existing = existingCustomers.find { it.name.equals(cleanName, ignoreCase = true) }
                if (existing == null) {
                    val newCust = CustomerEntity(
                        id = "CUST_${System.currentTimeMillis()}_${newEntities.size}_${java.util.UUID.randomUUID().toString().take(4)}",
                        name = cleanName,
                        phoneNumber = entity.phoneNumber.trim(),
                        address = entity.address.trim(),
                        label = entity.customerLabel.ifBlank { "Pelanggan Nota" },
                        createdAt = System.currentTimeMillis()
                    )
                    newEntities.add(newCust)
                    existingCustomers.add(newCust)
                } else if ((existing.phoneNumber.isBlank() && entity.phoneNumber.isNotBlank()) ||
                           (existing.address.isBlank() && entity.address.isNotBlank())) {
                    val updated = existing.copy(
                        phoneNumber = if (existing.phoneNumber.isBlank()) entity.phoneNumber.trim() else existing.phoneNumber,
                        address = if (existing.address.isBlank()) entity.address.trim() else existing.address
                    )
                    customerDao.insertCustomer(updated)
                    existingCustomers.remove(existing)
                    existingCustomers.add(updated)
                    updatedCount++
                }
            }
        }

        if (newEntities.isNotEmpty()) {
            customerDao.insertCustomers(newEntities)
        }
        return Pair(newEntities.size, updatedCount)
    }

    fun importCustomersFromNotas(onComplete: (Int) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val (added, updated) = autoSyncCustomersFromNotasInternal()
            if (added > 0 || updated > 0) {
                scheduleAutoBackup(showToast = false)
            }
            withContext(Dispatchers.Main) {
                onComplete(added + updated)
            }
        }
    }

    fun importProductsFromNotas(onComplete: (Int) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentNotas = dao.getAllNotasDirect()
            val existingProducts = productDao.getAllProductsDirect().map { it.name.lowercase().trim() }.toSet()
            val newEntities = mutableListOf<ProductEntity>()

            currentNotas.forEach { entity ->
                try {
                    val items = jsonFormat.decodeFromString<List<NotaItemInput>>(entity.itemsJson)
                    items.forEach { item ->
                        val cleanName = item.name.trim()
                        if (cleanName.isNotBlank() &&
                            !existingProducts.contains(cleanName.lowercase()) &&
                            newEntities.none { it.name.equals(cleanName, ignoreCase = true) }
                        ) {
                            val priceVal = item.price.trim().replace(".", "").replace(",", "").toLongOrNull() ?: 0L
                            val unitVal = item.unit.trim().ifBlank { "Pcs" }
                            val inferredCat = NotaCategoryEngine.inferProductCategory(
                                productName = cleanName,
                                rules = _categoryRules.value,
                                fallback = NotaCategoryEngine.getFallbackCategory(_categoryRules.value)
                            )
                            newEntities.add(
                                ProductEntity(
                                    id = "PROD_${System.currentTimeMillis()}_${newEntities.size}",
                                    name = cleanName,
                                    price = priceVal,
                                    unit = unitVal,
                                    category = inferredCat,
                                    code = "",
                                    createdAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    // ignore
                }
            }

            if (newEntities.isNotEmpty()) {
                productDao.insertProducts(newEntities)
                scheduleAutoBackup(showToast = false)
            }
            withContext(Dispatchers.Main) {
                onComplete(newEntities.size)
            }
        }
    }

    private fun loadDeletedUnits(): Set<String> {
        return prefs.getStringSet("deleted_units", emptySet()) ?: emptySet()
    }

    fun triggerAutoBackup(showToast: Boolean = true) {
        autoBackupDebounceJob?.cancel()
        backupScope.launch { performAutoBackup(showToast = showToast) }
    }

    private fun loadProfile(): BusinessProfile {
        return BusinessProfile(
            name = prefs.getString("bp_name", "ECO TOBACCO") ?: "ECO TOBACCO",
            address = prefs.getString("bp_address", "Jaten") ?: "Jaten",
            notes = prefs.getString("bp_notes", "Terima kasih atas kunjungan Anda") ?: "",
            logoUri = prefs.getString("bp_logo", null),
            bankName = prefs.getString("bp_bank_name", "BCA") ?: "BCA",
            bankAccount = prefs.getString("bp_bank_acc", "1234567890") ?: "1234567890",
            bankHolder = prefs.getString("bp_bank_holder", "Eko Febri") ?: "Eko Febri",
            qrisUri = prefs.getString("bp_qris", null),
            eWalletInfo = prefs.getString("bp_ewallet", "DANA: 081234567890") ?: ""
        )
    }

    private fun loadConfig(): InvoiceConfig {
        return InvoiceConfig(
            template = prefs.getString("cfg_template", "Modern") ?: "Modern",
            paperSize = prefs.getString("cfg_paper", "58mm") ?: "58mm",
            showLogo = prefs.getBoolean("cfg_logo", true),
            showFooter = prefs.getBoolean("cfg_footer", true),
            showSignature = prefs.getBoolean("cfg_signature", false)
        )
    }

    fun generateNextInvoiceNumber(dateStr: String? = null): String {
        return generateRefCode(dateStr)
    }

    private fun generateRefCode(dateStr: String? = null): String {
        val datePattern = try {
            val date = if (!dateStr.isNullOrBlank()) {
                SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).parse(dateStr)
                    ?: SimpleDateFormat("dd MMM yyyy", Locale.US).parse(dateStr)
                    ?: Date()
            } else {
                Date()
            }
            SimpleDateFormat("yyMMdd", Locale.US).format(date)
        } catch (e: Exception) {
            SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        }

        val prefix = "INV-$datePattern-"
        val currentList = notas.value
        var maxSeq = 0

        for (nota in currentList) {
            val code = nota.referenceCode.trim()
            if (code.startsWith(prefix, ignoreCase = true)) {
                val numPart = code.removePrefix(prefix).takeWhile { it.isDigit() }
                val num = numPart.toIntOrNull()
                if (num != null && num > maxSeq) {
                    maxSeq = num
                }
            }
        }

        val nextNum = maxSeq + 1
        return String.format(Locale.US, "INV-%s-%03d", datePattern, nextNum)
    }

    fun importBackup(container: BackupContainer, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                container.businessProfile?.let {
                    saveBusinessProfile(it)
                }
                container.invoiceConfig?.let {
                    saveInvoiceConfig(it)
                }
                if (container.categoryRules.isNotEmpty()) {
                    saveCategoryRulesInternal(container.categoryRules)
                }
                val activeRules = _categoryRules.value
                val backupProducts = container.products
                for (prod in backupProducts) {
                    val prodId = prod.id.ifBlank { "PROD_${System.currentTimeMillis()}" }
                    val syncedCategory = NotaCategoryEngine.inferProductCategory(
                        productName = prod.name,
                        rules = activeRules,
                        fallback = NotaCategoryEngine.getFallbackCategory(activeRules)
                    )
                    val prodEntity = ProductEntity(
                        id = prodId,
                        name = prod.name,
                        price = prod.price,
                        unit = prod.unit.ifBlank { "Pcs" },
                        category = syncedCategory,
                        code = prod.code,
                        createdAt = if (prod.createdAt > 0) prod.createdAt else System.currentTimeMillis()
                    )
                    productDao.insertProduct(prodEntity)
                }
                val allKnownProducts = withContext(Dispatchers.IO) {
                    try {
                        productDao.getAllProductsDirect().map {
                            Product(it.id, it.name, it.price, it.unit, it.category, it.code, it.createdAt)
                        }
                    } catch (_: Exception) {
                        backupProducts
                    }
                }
                for (nota in container.notas) {
                    val itemsJson = try {
                        jsonFormat.encodeToString(nota.items)
                    } catch (e: Exception) {
                        "[]"
                    }
                    val resolvedCat = nota.category.trim().ifBlank {
                        NotaCategoryEngine.resolveNotaCategory(nota.items, allKnownProducts, activeRules)
                    }
                    val entity = NotaEntity(
                        id = nota.id,
                        referenceCode = nota.referenceCode,
                        customerName = nota.customerName,
                        phoneNumber = nota.phoneNumber,
                        address = nota.address,
                        customerLabel = nota.customerLabel,
                        date = nota.date,
                        total = nota.total,
                        status = normalizeNotaStatus(nota.status),
                        subtotal = nota.subtotal,
                        taxPercent = nota.taxPercent,
                        discount = nota.discount,
                        shippingCost = nota.shippingCost,
                        deposit = nota.deposit,
                        paymentMethod = normalizePaymentMethod(nota.paymentMethod),
                        notes = nota.notes,
                        itemsJson = itemsJson,
                        isPickedUp = nota.isPickedUp,
                        category = resolvedCat
                    )
                    dao.insertNota(entity)
                }
                for (cust in container.customers) {
                    val custId = cust.id.ifBlank { "CUST_${System.currentTimeMillis()}" }
                    val custEntity = CustomerEntity(
                        id = custId,
                        name = cust.name,
                        phoneNumber = cust.phoneNumber,
                        address = cust.address,
                        label = cust.label,
                        createdAt = if (cust.createdAt > 0) cust.createdAt else System.currentTimeMillis()
                    )
                    customerDao.insertCustomer(custEntity)
                }
                autoBackupDebounceJob?.cancel()
                performAutoBackup(showToast = false)
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Gagal memulihkan data")
            }
        }
    }

    private suspend fun performAutoBackup(showToast: Boolean = false) = withContext(Dispatchers.IO) {
        autoBackupMutex.withLock {
        try {
            val app = getApplication<Application>()
            val allEntities = dao.getAllNotasDirect()
            val fullNotasList = allEntities.map { entity ->
                val items = try {
                    jsonFormat.decodeFromString<List<NotaItemInput>>(entity.itemsJson)
                } catch (e: Exception) {
                    emptyList()
                }
                Nota(
                    id = entity.id,
                    referenceCode = entity.referenceCode,
                    customerName = entity.customerName,
                    phoneNumber = entity.phoneNumber,
                    address = entity.address,
                    customerLabel = entity.customerLabel,
                    date = entity.date,
                    total = entity.total,
                    status = normalizeNotaStatus(entity.status),
                    subtotal = entity.subtotal,
                    taxPercent = entity.taxPercent,
                    discount = entity.discount,
                    shippingCost = entity.shippingCost,
                    deposit = entity.deposit,
                    paymentMethod = normalizePaymentMethod(entity.paymentMethod),
                    notes = entity.notes,
                    items = items,
                    isPickedUp = entity.isPickedUp,
                    category = entity.category.trim()
                )
            }

            val productEntities = productDao.getAllProductsDirect()
            val productList = productEntities.map {
                Product(
                    id = it.id,
                    name = it.name,
                    price = it.price,
                    unit = it.unit,
                    category = it.category,
                    code = it.code,
                    createdAt = it.createdAt
                )
            }

            val customerEntities = customerDao.getAllCustomersDirect()
            val customerList = customerEntities.map {
                Customer(
                    id = it.id,
                    name = it.name,
                    phoneNumber = it.phoneNumber,
                    address = it.address,
                    label = it.label,
                    createdAt = it.createdAt
                )
            }

            val currentRules = _categoryRules.value
            val container = BackupContainer(
                businessProfile = _businessProfile.value,
                invoiceConfig = _invoiceConfig.value,
                notas = fullNotasList,
                products = productList,
                customers = customerList,
                categoryRules = currentRules
            )
            val prettyJson = Json { prettyPrint = true; ignoreUnknownKeys = true }.encodeToString(container)

            // 1. Ekspor format ZIP (Lengkap dengan file gambar Logo & QRIS)
            try {
                com.ekofebri.nota.utils.BackupUtils.exportToZip(
                    context = app,
                    notas = fullNotasList,
                    businessProfile = _businessProfile.value,
                    invoiceConfig = _invoiceConfig.value,
                    products = productList,
                    customers = customerList,
                    categoryRules = currentRules,
                    showToast = false
                )
            } catch (e: Exception) { }

            // 2. Ekspor format JSON standar ke penyimpanan internal & app-private (aman tanpa izin storage)
            try {
                val internalDir = File(app.filesDir, "backups/NotaKasir")
                if (!internalDir.exists()) internalDir.mkdirs()
                File(internalDir, "nota_backup.json").writeText(prettyJson)
            } catch (e: Exception) { }

            try {
                val externalDir = File(app.getExternalFilesDir(null), "backups/NotaKasir")
                if (!externalDir.exists()) externalDir.mkdirs()
                File(externalDir, "nota_backup.json").writeText(prettyJson)
            } catch (e: Exception) { }

            // 3. Folder pilihan pengguna (SAF) - tanpa izin storage eksternal
            val writtenToSaf = com.ekofebri.nota.utils.SafBackup.write(
                app, "nota_backup.json", "application/json", prettyJson.toByteArray(Charsets.UTF_8)
            )

            if (showToast) {
                withContext(Dispatchers.Main) {
                    val msg = if (writtenToSaf) {
                        "✅ Auto-Backup (ZIP + Gambar & JSON) disimpan di folder:\n${com.ekofebri.nota.utils.SafBackup.getFolderLabel(app) ?: ""}"
                    } else {
                        "✅ Auto-Backup tersimpan di penyimpanan aplikasi (${fullNotasList.size} nota). Pilih folder backup agar tersimpan ke folder pilihan Anda."
                    }
                    Toast.makeText(app, msg, Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            if (showToast) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), "❌ Gagal Auto-Backup: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
        }
    }

    fun restoreLatestAutoBackup(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val app = getApplication<Application>()

                // 0. Folder backup pilihan pengguna (SAF) didahulukan: ZIP dulu, lalu JSON
                try {
                    val safZip = com.ekofebri.nota.utils.SafBackup.read(app, "nota_backup.zip")
                    val safContainer = if (safZip != null) {
                        com.ekofebri.nota.utils.BackupUtils.importFromZip(app, java.io.ByteArrayInputStream(safZip))
                    } else {
                        com.ekofebri.nota.utils.SafBackup.read(app, "nota_backup.json")?.let {
                            com.ekofebri.nota.utils.BackupUtils.importFromJson(app, String(it, Charsets.UTF_8))
                        }
                    }
                    if (safContainer != null && (safContainer.notas.isNotEmpty() || safContainer.businessProfile != null)) {
                        importBackup(
                            container = safContainer,
                            onSuccess = { onSuccess(safContainer.notas.size) },
                            onError = { onError(it) }
                        )
                        return@launch
                    }
                } catch (e: Exception) {
                    // Lanjut ke penyimpanan internal aplikasi bila SAF belum diatur
                }

                // 1. Coba pulihkan dari file .ZIP di penyimpanan aplikasi terlebih dahulu
                val candidateZipFiles = listOf(
                    File(app.filesDir, "backups/NotaKasir/nota_backup.zip"),
                    File(app.getExternalFilesDir(null), "backups/NotaKasir/nota_backup.zip")
                )

                for (zipFile in candidateZipFiles) {
                    if (zipFile.exists() && zipFile.length() > 0) {
                        try {
                            val container = java.io.FileInputStream(zipFile).use { stream ->
                                com.ekofebri.nota.utils.BackupUtils.importFromZip(app, stream)
                            }
                            if (container != null && (container.notas.isNotEmpty() || container.businessProfile != null)) {
                                importBackup(
                                    container = container,
                                    onSuccess = { onSuccess(container.notas.size) },
                                    onError = { onError(it) }
                                )
                                return@launch
                            }
                        } catch (e: Exception) {
                            // Coba file berikutnya jika terjadi masalah
                        }
                    }
                }

                // 2. Fallback: Coba pulihkan dari file .JSON di penyimpanan aplikasi
                val candidateFiles = listOf(
                    File(app.filesDir, "backups/NotaKasir/nota_backup.json"),
                    File(app.getExternalFilesDir(null), "backups/NotaKasir/nota_backup.json"),
                    File(app.filesDir, "backups/nota_auto_backup.json"),
                    File(app.getExternalFilesDir(null), "backups/nota_auto_backup.json")
                )

                var backupJson: String? = null
                for (file in candidateFiles) {
                    if (file.exists() && file.length() > 0) {
                        try {
                            backupJson = file.readText()
                            if (!backupJson.isNullOrBlank()) break
                        } catch (e: Exception) {
                            // Coba file berikutnya jika terjadi kendala
                        }
                    }
                }

                if (backupJson.isNullOrBlank()) {
                    onError("Belum ada cadangan di folder backup SAF atau penyimpanan aplikasi. Pilih folder backup atau impor file (.ZIP / .JSON) secara manual.")
                    return@launch
                }

                val container = com.ekofebri.nota.utils.BackupUtils.importFromJson(app, backupJson)
                if (container != null && (container.notas.isNotEmpty() || container.businessProfile != null)) {
                    importBackup(
                        container = container,
                        onSuccess = { onSuccess(container.notas.size) },
                        onError = { onError(it) }
                    )
                } else {
                    onError("File backup kosong atau rusak.")
                }
            } catch (e: Exception) {
                onError("Gagal memulihkan: ${e.localizedMessage}")
            }
        }
    }
}
