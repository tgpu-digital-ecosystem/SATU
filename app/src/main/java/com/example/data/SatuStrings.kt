package com.example.data

/**
 * Exhaustive 6-language string catalog for SATU 2.0.
 * Zero Planned labels. Verified for 100% key parity across MS, EN, AR, ZH, TA, ID via JVM tests.
 */
object SatuStrings {

    data class Entry(
        val ms: String,
        val en: String,
        val ar: String,
        val zh: String,
        val ta: String,
        val id: String
    ) {
        fun of(lang: AppLanguage): String = when (lang) {
            AppLanguage.MS -> ms
            AppLanguage.EN -> en
            AppLanguage.AR -> ar
            AppLanguage.ZH -> zh
            AppLanguage.TA -> ta
            AppLanguage.ID -> id
        }
    }

    val catalog: Map<String, Entry> = mapOf(
        // Brand & Navigation
        "tagline" to Entry(
            ms = "Nota. Kira. Reka. Jual. AI. Semua dalam SATU.",
            en = "Notes. Calc. Design. Sell. AI. All in SATU.",
            ar = "ملاحظات. حاسبة. تصميم. مبيعات. ذكاء اصطناعي.",
            zh = "笔记、计算、设计、销售、AI，一站搞定。",
            ta = "குறிப்பு. கணக்கு. வடிவமைப்பு. விற்பனை. AI.",
            id = "Catatan. Hitung. Desain. Jual. AI. Semua dalam SATU."
        ),
        "nav_home" to Entry("Utama", "Home", "الرئيسية", "首页", "முகப்பு", "Beranda"),
        "nav_notes" to Entry("Nota", "Notes", "ملاحظات", "笔记", "குறிப்பு", "Catatan"),
        "nav_calc" to Entry("Kira", "Calc", "الحاسبة", "计算", "கணக்கு", "Hitung"),
        "nav_design" to Entry("Reka", "Design", "التصميم", "设计", "வடிவம்", "Desain"),
        "nav_jual" to Entry("Jual", "Sell", "المبيعات", "销售", "விற்பனை", "Jual"),
        "nav_docs" to Entry("Dokumen", "Documents", "المستندات", "单据", "ஆவணங்கள்", "Dokumen"),
        "nav_ai" to Entry("SATU AI", "SATU AI", "ذكاء SATU", "SATU AI", "SATU AI", "SATU AI"),
        "nav_settings" to Entry("Tetapan", "Settings", "الإعدادات", "设置", "அமைப்புகள்", "Pengaturan"),

        // Common actions
        "action_save" to Entry("Simpan", "Save", "حفظ", "保存", "சேமி", "Simpan"),
        "action_cancel" to Entry("Batal", "Cancel", "إلغاء", "取消", "ரத்து", "Batal"),
        "action_confirm" to Entry("Sahkan", "Confirm", "تأكيد", "确认", "உறுதி", "Konfirmasi"),
        "action_delete" to Entry("Padam", "Delete", "حذف", "删除", "நீக்கு", "Hapus"),
        "action_share" to Entry("Kongsi", "Share", "مشاركة", "分享", "பகிர்", "Bagikan"),
        "action_add" to Entry("Tambah", "Add", "إضافة", "添加", "சேர்", "Tambah"),
        "action_close" to Entry("Tutup", "Close", "إغلاق", "关闭", "மூடு", "Tutup"),
        "action_all" to Entry("Semua", "All", "الكل", "全部", "அனைத்தும்", "Semua"),
        "action_active" to Entry("Aktif", "Active", "نشط", "进行中", "செயல்", "Aktif"),
        "action_archived" to Entry("Arkib", "Archived", "مؤرشف", "已归档", "காப்பகம்", "Arsip"),
        "action_view_all" to Entry("Lihat semua", "View all", "عرض الكل", "查看全部", "அனைத்தையும் பார்", "Lihat semua"),
        "action_whatsapp" to Entry("WhatsApp", "WhatsApp", "واتساب", "WhatsApp", "வாட்ஸ்அப்", "WhatsApp"),
        "action_print" to Entry("Cetak", "Print", "طباعة", "打印", "அச்சிடு", "Cetak"),
        "action_pdf" to Entry("PDF", "PDF", "PDF", "PDF", "PDF", "PDF"),

        // Home Dashboard (Premium Fintech Workspace)
        "home_greeting" to Entry("Selamat kembali", "Welcome back", "أهلاً بعودتك", "欢迎回来", "மீண்டும் வருக", "Selamat datang"),
        "home_greeting_default" to Entry("Usahawan", "Seller", "رائد الأعمال", "商家", "வணிகர்", "Pengusaha"),
        "home_overview_label" to Entry("Ringkasan Perniagaan", "Business Overview", "نظرة عامة على الأعمال", "经营概览", "வணிக சுருக்கம்", "Ringkasan Bisnis"),
        "home_offline_badge" to Entry("Rekod tempatan", "On-device records", "سجلات محلية", "本地离线记录", "சாதன பதிவுகள்", "Data lokal"),
        "home_paid_sales" to Entry("Jualan Dibayar", "Paid Sales", "المبيعات المدفوعة", "已收销售额", "பெற்ற விற்பனை", "Penjualan Lunas"),
        "home_outstanding" to Entry("Tertunggak", "Outstanding", "المبالغ المستحقة", "待收款", "நிலுவைத் தொகை", "Belum Lunas"),
        "home_expenses" to Entry("Perbelanjaan", "Expenses", "المصروفات", "支出", "செலவுகள்", "Pengeluaran"),
        "home_profit" to Entry("Anggaran Untung", "Est. Profit", "الربح التقديري", "预计利润", "மதிப்பீட்டு லாபம்", "Estimasi Laba"),
        "home_quick_actions" to Entry("Tindakan Pantas", "Quick Actions", "إجراءات سريعة", "快捷操作", "விரைவு செயல்கள்", "Aksi Cepat"),
        "home_recent_title" to Entry("Aktiviti Terkini", "Recent Activity", "النشاط الأخير", "最近动态", "சமீபத்திய செயல்பாடு", "Aktivitas Terbaru"),
        "home_empty_activity" to Entry(
            "Belum ada transaksi. Mula dengan Nota, Kira, atau Dokumen pertama anda.",
            "No transactions yet. Start with your first Note, Calculation, or Document.",
            "لا توجد معاملات بعد. ابدأ بإنشاء أول ملاحظة أو حساب أو مستند.",
            "暂无交易记录。请创建您的第一条笔记、计算或单据。",
            "இன்னும் பரிவர்த்தனைகள் இல்லை. முதல் குறிப்பு அல்லது ஆவணத்தைத் தொடங்குங்கள்.",
            "Belum ada transaksi. Mulai dengan Catatan, Hitung, atau Dokumen pertama."
        ),
        "home_chart_title" to Entry("Trend Dokumen", "Document Trend", "مؤشر المستندات", "单据趋势", "ஆவணப் போக்கு", "Tren Dokumen"),
        "home_completed_orders" to Entry("pesanan selesai", "orders done", "طلبات مكتملة", "已完成订单", "நிறைவடைந்த ஆர்டர்கள்", "pesanan selesai"),
        "home_top_products" to Entry("Produk Utama", "Top Products", "أبرز المنتجات", "热销商品", "முக்கிய தயாரிப்புகள்", "Produk Unggulan"),
        "home_repeat_customers" to Entry("Pelanggan berulang", "Repeat customers", "العملاء المتكررون", "复购客户", "மீண்டும் வாங்கியோர்", "Pelanggan tetap"),
        "home_sub_notes" to Entry("aktif", "active", "نشط", "进行中", "செயல்", "aktif"),
        "home_sub_calc" to Entry("Modal & margin", "Cost & margin", "التكلفة والهامش", "成本与利润率", "செலவு & லாபம்", "Modal & margin"),
        "home_sub_design" to Entry("11 templat promo", "11 promo templates", "11 قالباً ترويجياً", "11 套宣传模板", "11 விளம்பர வார்ப்புருக்கள்", "11 templat promo"),
        "home_sub_jual" to Entry("pesanan", "orders", "طلبات", "订单", "ஆர்டர்கள்", "pesanan"),
        "home_sub_ai" to Entry("Ekstrak & draf balas", "Extract & draft reply", "استخراج ومسودة رد", "提取与回复草稿", "பிரித்தெடு & பதில்", "Ekstrak & draf"),
        "home_sub_docs" to Entry("QTN · INV · RCP", "QTN · INV · RCP", "عروض · فواتير · إيصالات", "报价 · 发票 · 收据", "மதிப்பீடு · ரசீது", "QTN · INV · RCP"),
        "home_share_title" to Entry("Kongsi SATU", "Share SATU", "مشاركة SATU", "分享 SATU", "SATU பகிர்", "Bagikan SATU"),
        "home_share_desc" to Entry(
            "Nota & dokumen ialah rekod perniagaan biasa (bukan e-Invois LHDN).",
            "Generated documents are ordinary records (not LHDN-validated e-Invoices).",
            "المستندات المُنشأة سجلات تجارية عادية وليست فواتير إلكترونية معتمدة.",
            "生成的单据为普通商业记录（非 LHDN 电子发票）。",
            "உருவாக்கப்பட்ட ஆவணங்கள் சாதாரண வணிகப் பதிவுகளே (LHDN மின்-விலைப்பட்டியல் அல்ல).",
            "Dokumen adalah catatan usaha biasa (bukan e-Faktur resmi)."
        ),

        // Categories
        "cat_business" to Entry("Perniagaan", "Business", "الأعمال", "商业", "வணிகம்", "Bisnis"),
        "cat_customer" to Entry("Pelanggan", "Customer", "العميل", "客户", "வாடிக்கையாளர்", "Pelanggan"),
        "cat_product_idea" to Entry("Idea Produk", "Product Idea", "فكرة منتج", "产品创意", "தயாரிப்பு யோசனை", "Ide Produk"),
        "cat_task" to Entry("Tugasan", "Task", "مهمة", "任务", "பணி", "Tugas"),
        "cat_checklist" to Entry("Senarai Semak", "Checklist", "قائمة تحقق", "清单", "சரிபார்ப்புப் பட்டியல்", "Daftar Periksa"),
        "cat_order" to Entry("Pesanan", "Order", "طلب", "订单", "ஆர்டர்", "Pesanan"),

        // Document types
        "doc_type_qtn" to Entry("SEBUT HARGA", "QUOTATION", "عرض سعر", "报价单", "விலைமதிப்பீடு", "PENAWARAN"),
        "doc_type_inv" to Entry("INVOICE", "INVOICE", "فاتورة", "发票", "விலைப்பட்டியல்", "TAGIHAN"),
        "doc_type_rcp" to Entry("RESIT", "RECEIPT", "إيصال", "收据", "ரசீது", "KWITANSI"),
        "doc_disclaimer" to Entry(
            "Dokumen biasa dijana dengan SATU · Bukan e-Invois LHDN.",
            "Ordinary document generated with SATU · Not an LHDN-validated e-Invoice.",
            "مستند عادي أُنشئ باستخدام SATU · ليس فاتورة إلكترونية معتمدة.",
            "由 SATU 生成的普通商业单据 · 非 LHDN 电子发票。",
            "SATU மூலம் உருவாக்கப்பட்ட சாதாரண ஆவணம் · LHDN மின்-விலைப்பட்டியல் அல்ல.",
            "Dokumen biasa dibuat dengan SATU · Bukan e-Faktur LHDN."
        ),

        // Order statuses (7 states)
        "status_draft" to Entry("Draf", "Draft", "مسودة", "草稿", "வரைவு", "Draf"),
        "status_confirmed" to Entry("Disahkan", "Confirmed", "مؤكد", "已确认", "உறுதி", "Dikonfirmasi"),
        "status_preparing" to Entry("Disediakan", "Preparing", "قيد التجهيز", "准备中", "தயாராகிறது", "Disiapkan"),
        "status_ready" to Entry("Sedia", "Ready", "جاهز", "已备好", "தயார்", "Siap"),
        "status_delivered" to Entry("Dihantar", "Delivered", "تم التوصيل", "已送达", "விநியோகம்", "Terkirim"),
        "status_completed" to Entry("Selesai", "Completed", "مكتمل", "已完成", "நிறைவு", "Selesai"),
        "status_cancelled" to Entry("Dibatalkan", "Cancelled", "ملغى", "已取消", "ரத்து", "Dibatalkan"),

        // Notes screen
        "notes_subtitle" to Entry(
            "Kategori, tag, pin, arkib, senarai semak & ringkasan AI.",
            "Categories, tags, pin, archive, checklists & AI summaries.",
            "تصنيفات ووسوم وتثبيت وأرشفة وقوائم تحقق وملخصات ذكية.",
            "分类、标签、置顶、归档、清单与 AI 摘要。",
            "வகைகள், குறிச்சொற்கள், பின், காப்பகம், பட்டியல் மற்றும் AI சுருக்கம்.",
            "Kategori, tag, semat, arsip, daftar periksa & ringkasan AI."
        ),
        "notes_search" to Entry("Cari nota atau tag", "Search notes or tags", "ابحث في الملاحظات أو الوسوم", "搜索笔记或标签", "குறிப்புகளைத் தேடு", "Cari catatan atau tag"),
        "notes_new" to Entry("Nota baharu", "New note", "ملاحظة جديدة", "新建笔记", "புதிய குறிப்பு", "Catatan baru"),
        "notes_empty" to Entry(
            "Tiada nota ditemui. Tekan 'Nota baharu' untuk bermula.",
            "No notes found. Tap 'New note' to get started.",
            "لا توجد ملاحظات. اضغط 'ملاحظة جديدة' للبدء.",
            "未找到笔记，请点击“新建笔记”开始。",
            "குறிப்புகள் இல்லை. தொடங்க 'புதிய குறிப்பு' என்பதைத் தட்டவும்.",
            "Belum ada catatan. Tekan 'Catatan baru' untuk mulai."
        ),
        "notes_title_field" to Entry("Tajuk / Pelanggan", "Title / Customer", "العنوان / العميل", "标题 / 客户", "தலைப்பு / வாடிக்கையாளர்", "Judul / Pelanggan"),
        "notes_detail_field" to Entry("Butiran nota", "Note details", "تفاصيل الملاحظة", "笔记内容", "குறிப்பு விவரம்", "Detail catatan"),
        "notes_reminder_field" to Entry("Peringatan", "Reminder", "تذكير", "提醒", "நினைவூட்டல்", "Pengingat"),
        "notes_phone_field" to Entry("Telefon", "Phone", "الهاتف", "电话", "தொலைபேசி", "Telepon"),
        "notes_checklist_item" to Entry("Item semak", "Checklist item", "عنصر القائمة", "清单项", "பட்டியல் உருப்படி", "Item periksa"),
        "notes_tag_field" to Entry("Tag", "Tag", "وسم", "标签", "குறிச்சொல்", "Tag"),
        "notes_to_invoice" to Entry("Ke Invoice", "To Invoice", "تحويل لفاتورة", "转为发票", "விலைப்பட்டியலாக மாற்று", "Ke Tagihan"),
        "notes_pin_badge" to Entry("PIN", "PIN", "مثبّت", "置顶", "பின்", "SEMAT"),

        // Calculator screen
        "calc_subtitle" to Entry(
            "Kiraan tepat BigDecimal: modal, margin vs markup & titik pulang modal.",
            "Decimal-safe BigDecimal costing: margin vs markup & break-even.",
            "حساب دقيق للتكلفة والربح والهامش ونقطة التعادل.",
            "精确成本核算：毛利率、加价率与盈亏平衡点。",
            "துல்லியமான செலவு, லாப வரம்பு மற்றும் சமநிலை கணக்கீடு.",
            "Hitung akurat BigDecimal: modal, margin vs markup & titik impas."
        ),
        "calc_ingredient" to Entry("Bahan / unit (RM)", "Ingredient / unit", "المواد / وحدة", "原料 / 件", "பொருள் / அலகு", "Bahan / unit"),
        "calc_packaging" to Entry("Bungkusan / unit", "Packaging / unit", "التغليف / وحدة", "包装 / 件", "பொதி / அலகு", "Kemasan / unit"),
        "calc_price" to Entry("Harga jual / unit", "Selling price / unit", "سعر البيع / وحدة", "售价 / 件", "விற்பனை விலை", "Harga jual / unit"),
        "calc_qty" to Entry("Kuantiti", "Quantity", "الكمية", "数量", "அளவு", "Jumlah"),
        "calc_delivery" to Entry("Penghantaran (RM)", "Delivery (RM)", "التوصيل", "运费 (RM)", "விநியோகம் (RM)", "Pengiriman (RM)"),
        "calc_extra" to Entry("Kos tetap lain", "Extra fixed cost", "تكاليف ثابتة أخرى", "其他固定成本", "கூடுதல் செலவு", "Biaya tetap lain"),
        "calc_discount" to Entry("Diskaun keseluruhan (RM)", "Total discount (RM)", "إجمالي الخصم", "总折扣 (RM)", "மொத்த தள்ளுபடி", "Diskon total (RM)"),
        "calc_net_rev" to Entry("Jualan bersih", "Net revenue", "صافي المبيعات", "净收入", "நிகர வருவாய்", "Pendapatan bersih"),
        "calc_total_cost" to Entry("Jumlah kos", "Total cost", "إجمالي التكلفة", "总成本", "மொத்த செலவு", "Total biaya"),
        "calc_gross_profit" to Entry("Untung kasar", "Gross profit", "إجمالي الربح", "毛利润", "மொத்த லாபம்", "Laba kotor"),
        "calc_net_profit" to Entry("Anggaran untung bersih", "Net profit estimate", "صافي الربح التقديري", "预计净利润", "நிகர லாப மதிப்பீடு", "Estimasi laba bersih"),
        "calc_margin" to Entry("Margin", "Margin", "الهامش", "毛利率", "வரம்பு", "Margin"),
        "calc_markup" to Entry("Markup", "Markup", "نسبة الزيادة", "加价率", "கூடுதல் %", "Markup"),
        "calc_bep" to Entry("BEP", "BEP", "التعادل", "盈亏点", "சமநிலை", "BEP"),
        "calc_unit" to Entry("unit", "units", "وحدة", "件", "அலகு", "unit"),
        "calc_create_inv" to Entry("Buat Invoice", "Create Invoice", "إنشاء فاتورة", "生成发票", "விலைப்பட்டியல் உருவாக்கு", "Buat Tagihan"),
        "calc_create_qtn" to Entry("Sebut Harga", "Quotation", "عرض سعر", "报价单", "விலைமதிப்பீடு", "Penawaran"),
        "calc_coach_title" to Entry("Panduan Kira Pintar", "Smart Cost Coach", "مرشد التكلفة", "智能成本提示", "செலவு வழிகாட்டி", "Panduan Hitung Pintar"),
        "calc_expense_title" to Entry("Lejar Perbelanjaan", "Expense Ledger", "سجل المصروفات", "支出账本", "செலவு பதிவேடு", "Buku Pengeluaran"),
        "calc_expense_cat" to Entry("Kategori", "Category", "الفئة", "类别", "வகை", "Kategori"),
        "calc_expense_desc" to Entry("Penerangan", "Description", "الوصف", "说明", "விளக்கம்", "Keterangan"),
        "calc_expense_add" to Entry("Tambah Perbelanjaan", "Add Expense", "إضافة مصروف", "添加支出", "செலவு சேர்", "Tambah Pengeluaran"),
        "coach_review" to Entry(
            "Masukkan kos, harga, kuantiti dan kos tambahan yang sah. Kuantiti mesti lebih daripada sifar.",
            "Enter valid non-negative costs and prices, with a quantity above zero.",
            "أدخل تكلفة وسعراً وكمية صالحة. يجب أن تكون الكمية أكبر من صفر.",
            "请输入有效的非负成本与价格，且数量须大于零。",
            "சரியான செலவு, விலை மற்றும் பூஜ்யத்தை விட அதிகமான அளவை உள்ளிடவும்.",
            "Masukkan biaya, harga, dan jumlah yang valid (> 0)."
        ),
        "coach_loss" to Entry(
            "Anggaran jualan belum menampung kos. Semak harga sebelum keluarkan dokumen.",
            "Estimated sales do not cover entered costs. Review pricing before issuing documents.",
            "المبيعات المقدّرة لا تغطي التكاليف المدخلة. راجع الأسعار قبل إصدار المستندات.",
            "预计销售额不足以覆盖成本，请在开单前检查定价。",
            "மதிப்பிட்ட விற்பனை செலவை ஈடுகட்டவில்லை. விலையைச் சரிபார்க்கவும்.",
            "Estimasi penjualan belum menutup biaya. Periksa harga sebelum membuat dokumen."
        ),
        "coach_breakeven" to Entry(
            "Anggaran jualan hampir pada titik pulang modal; kos lain belum diambil kira.",
            "Estimate is near break-even; unentered expenses are not included.",
            "التقدير قريب من نقطة التعادل ولا يشمل النفقات غير المدخلة.",
            "预计接近盈亏平衡点，未计入其他未记录费用。",
            "மதிப்பீடு சமநிலைக்கு அருகில் உள்ளது; பிற செலவுகள் சேர்க்கப்படவில்லை.",
            "Estimasi mendekati titik impas; biaya lain belum termasuk."
        ),
        "coach_profit" to Entry(
            "Anggaran jualan melebihi kos yang diisi. Asingkan rizab untuk kos luar jangka.",
            "Estimated sales cover entered costs. Keep a buffer for unrecorded expenses.",
            "المبيعات المقدّرة تغطي التكاليف المدخلة. ضع هامشاً للنفقات الأخرى.",
            "预计销售额已覆盖成本，请预留其他隐性开支。",
            "மதிப்பிட்ட விற்பனை செலவுகளை ஈடுகட்டுகிறது. பிற செலவுகளுக்கு ஒதுக்கீடு செய்யுங்கள்.",
            "Estimasi penjualan menutup biaya. Sisihkan cadangan biaya tak terduga."
        ),
        "coach_caution" to Entry(
            "Panduan automatik berdasarkan angka di atas sahaja; bukan nasihat kewangan atau cukai.",
            "Automatic guidance from entered figures only; not financial, tax, or accounting advice.",
            "إرشادات آلية مبنية على الأرقام المدخلة فقط وليست نصيحة مالية أو ضريبية.",
            "以上仅为基于输入数据的自动估算，不构成财务或税务建议。",
            "உள்ளிட்ட எண்களின் அடிப்படையிலான தானியங்கி வழிகாட்டுதல் மட்டுமே.",
            "Panduan otomatis dari angka di atas saja; bukan nasihat keuangan atau pajak."
        ),

        // Documents screen
        "docs_subtitle" to Entry(
            "Sebut Harga → Invoice → Resit. Dokumen biasa — bukan e-Invois LHDN.",
            "Quotation → Invoice → Receipt. Ordinary records — not LHDN e-Invoices.",
            "عرض سعر ← فاتورة ← إيصال. مستندات تجارية عادية.",
            "报价单 → 发票 → 收据。普通商业记录（非 LHDN 电子发票）。",
            "விலைமதிப்பீடு → விலைப்பட்டியல் → ரசீது. சாதாரண பதிவுகள்.",
            "Penawaran → Tagihan → Kwitansi. Dokumen biasa — bukan e-Faktur."
        ),
        "docs_empty" to Entry("Tiada dokumen lagi.", "No documents yet.", "لا توجد مستندات بعد.", "暂无单据。", "ஆவணங்கள் இல்லை.", "Belum ada dokumen."),
        "docs_customer" to Entry("Pelanggan", "Customer", "العميل", "客户", "வாடிக்கையாளர்", "Pelanggan"),
        "docs_due_date" to Entry("Tarikh Akhir", "Due Date", "تاريخ الاستحقاق", "到期日", "காலக்கெடு", "Jatuh Tempo"),
        "docs_item" to Entry("Item", "Item", "الصنف", "项目", "பொருள்", "Item"),
        "docs_add_item" to Entry("+ Tambah Item", "+ Add Item", "+ إضافة صنف", "+ 添加项目", "+ பொருள் சேர்", "+ Tambah Item"),
        "docs_qty" to Entry("Qty", "Qty", "الكمية", "数量", "அளவு", "Qty"),
        "docs_price" to Entry("Harga", "Price", "السعر", "单价", "விலை", "Harga"),
        "docs_discount" to Entry("Diskaun (RM)", "Discount (RM)", "الخصم", "折扣 (RM)", "தள்ளுபடி", "Diskon (RM)"),
        "docs_delivery" to Entry("Hantar (RM)", "Delivery (RM)", "التوصيل", "运费 (RM)", "விநியோகம்", "Ongkir (RM)"),
        "docs_paid_received" to Entry("Bayaran Diterima", "Paid Amount", "المبلغ المستلم", "已付金额", "பெற்ற தொகை", "Sudah Dibayar"),
        "docs_pay_method" to Entry("Kaedah Bayar", "Payment Method", "طريقة الدفع", "付款方式", "செலுத்தும் முறை", "Metode Bayar"),
        "docs_balance" to Entry("Baki", "Balance", "المتبقي", "余额", "மீதி", "Sisa"),
        "docs_mark_paid" to Entry("Tanda Dibayar (RCP)", "Mark Paid (RCP)", "تأكيد الدفع (إيصال)", "标记已付 (收据)", "செலுத்தப்பட்டது (RCP)", "Tandai Lunas (RCP)"),
        "docs_paid_label" to Entry("Jumlah dibayar", "Amount paid", "المبلغ المدفوع", "实付金额", "செலுத்திய தொகை", "Jumlah dibayar"),
        "docs_date_label" to Entry("Tarikh", "Date", "التاريخ", "日期", "தேதி", "Tanggal"),
        "docs_converted_banner" to Entry("Sebut harga ditukar kepada Invoice.", "Quotation converted to Invoice.", "تم تحويل عرض السعر إلى فاتورة.", "报价单已转为发票。", "விலைமதிப்பீடு விலைப்பட்டியலாக மாற்றப்பட்டது.", "Penawaran diubah ke Tagihan."),

        // Design (Reka) screen
        "reka_subtitle" to Entry(
            "11 templat promo boleh ubah dengan eksport PNG/JPEG 1080×1080.",
            "11 editable promo templates with 1080×1080 PNG/JPEG export.",
            "11 قالباً ترويجياً قابلاً للتعديل مع تصدير PNG وJPEG.",
            "11 套可编辑宣传模板，支持 1080×1080 PNG/JPEG 导出。",
            "11 திருத்தக்கூடிய விளம்பர வார்ப்புருக்கள் மற்றும் PNG/JPEG ஏற்றுமதி.",
            "11 templat promo yang dapat diedit dengan ekspor PNG/JPEG 1080×1080."
        ),
        "reka_palette" to Entry("Tema warna", "Color theme", "نظام الألوان", "配色主题", "வண்ண தீம்", "Tema warna"),
        "reka_title" to Entry("Tajuk", "Title", "العنوان", "标题", "தலைப்பு", "Judul"),
        "reka_sub" to Entry("Subtajuk", "Subtitle", "العنوان الفرعي", "副标题", "துணைத் தலைப்பு", "Subjudul"),
        "reka_price" to Entry("Harga / CTA", "Price / CTA", "السعر / الدعوة", "价格 / 标语", "விலை / CTA", "Harga / CTA"),
        "reka_share_copy" to Entry("Kongsi Teks Promo", "Share Promo Text", "مشاركة نص الإعلان", "分享宣传文案", "விளம்பர உரையைப் பகிர்", "Bagikan Teks Promo"),
        "reka_png_saved" to Entry("PNG dieksport.", "PNG exported.", "تم تصدير PNG.", "已导出 PNG。", "PNG ஏற்றுமதி செய்யப்பட்டது.", "PNG diekspor."),
        "reka_jpg_saved" to Entry("JPEG dieksport.", "JPEG exported.", "تم تصدير JPEG.", "已导出 JPEG。", "JPEG ஏற்றுமதி செய்யப்பட்டது.", "JPEG diekspor."),
        "reka_cloud_disabled" to Entry(
            "Penjanaan imej AI awan (AWS) dinyahaktifkan sehingga diluluskan.",
            "Cloud AI image generation (AWS) is disabled pending approval.",
            "توليد الصور السحابي (AWS) معطّل بانتظار الموافقة.",
            "云端 AI 生图（AWS）已默认禁用，等待批准。",
            "கிளவுட் AI பட உருவாக்கம் (AWS) ஒப்புதலுக்காக நிறுத்தப்பட்டுள்ளது.",
            "Pembuatan gambar AI cloud (AWS) dinonaktifkan menunggu persetujuan."
        ),
        "tpl_menu" to Entry("Menu Makanan", "Food Menu", "قائمة الطعام", "美食菜单", "உணவுப் பட்டியல்", "Menu Makanan"),
        "tpl_catalogue" to Entry("Katalog Produk", "Product Catalogue", "كتالوج المنتجات", "产品目录", "தயாரிப்பு பட்டியல்", "Katalog Produk"),
        "tpl_promo" to Entry("Poster Promo", "Promo Poster", "ملصق ترويجي", "促销海报", "சலுகை சுவரொட்டி", "Poster Promo"),
        "tpl_pricelist" to Entry("Senarai Harga", "Price List", "قائمة الأسعار", "价格表", "விலைப் பட்டியல்", "Daftar Harga"),
        "tpl_festive" to Entry("Kempen Perayaan", "Festive Campaign", "حملة موسمية", "节日活动", "பண்டிகை சலுகை", "Kampanye Hari Raya"),
        "tpl_launch" to Entry("Pelancaran Produk", "Product Launch", "إطلاق منتج", "新品发布", "புதிய அறிமுகம்", "Peluncuran Produk"),
        "tpl_ig" to Entry("Hantaran IG", "Instagram Post", "منشور إنستغرام", "Instagram 海报", "Instagram பதிவு", "Postingan IG"),
        "tpl_wa" to Entry("Status WhatsApp", "WhatsApp Status", "حالة واتساب", "WhatsApp 状态", "வாட்ஸ்அப் நிலை", "Status WhatsApp"),
        "tpl_fb" to Entry("Hantaran FB", "Facebook Post", "منشور فيسبوك", "Facebook 帖文", "Facebook பதிவு", "Postingan FB"),
        "tpl_announce" to Entry("Pengumuman", "Announcement", "إعلان", "营业公告", "அறிவிப்பு", "Pengumuman"),
        "tpl_thanks" to Entry("Kad Terima Kasih", "Thank-You Card", "بطاقة شكر", "感谢卡", "நன்றி அட்டை", "Kartu Terima Kasih"),

        // Jual (Sell) screen
        "jual_subtitle" to Entry(
            "Urus pesanan (7 status), pelanggan, produk, stok & draf WhatsApp.",
            "Manage orders (7 statuses), customers, products, stock & WhatsApp drafts.",
            "إدارة الطلبات والعملاء والمنتجات والمخزون ومسودات واتساب.",
            "管理订单（7 种状态）、客户、商品、库存与 WhatsApp 草稿。",
            "ஆர்டர்கள், வாடிக்கையாளர்கள், தயாரிப்புகள் மற்றும் இருப்பு மேலாண்மை.",
            "Kelola pesanan (7 status), pelanggan, produk, stok & draf WhatsApp."
        ),
        "jual_tab_orders" to Entry("Pesanan", "Orders", "الطلبات", "订单", "ஆர்டர்கள்", "Pesanan"),
        "jual_tab_customers" to Entry("Pelanggan", "Customers", "العملاء", "客户", "வாடிக்கையாளர்கள்", "Pelanggan"),
        "jual_tab_products" to Entry("Produk", "Products", "المنتجات", "商品", "தயாரிப்புகள்", "Produk"),
        "jual_new_order" to Entry("Pesanan Baharu", "New Order", "طلب جديد", "新订单", "புதிய ஆர்டர்", "Pesanan Baru"),
        "jual_save_order" to Entry("Simpan Pesanan (Draf)", "Save Order (Draft)", "حفظ الطلب (مسودة)", "保存订单草稿", "ஆர்டர் சேமி (வரைவு)", "Simpan Pesanan (Draf)"),
        "jual_empty_orders" to Entry("Belum ada pesanan.", "No orders yet.", "لا توجد طلبات بعد.", "暂无订单。", "ஆர்டர்கள் இல்லை.", "Belum ada pesanan."),
        "jual_delivery_note" to Entry("Nota penghantaran / tarikh", "Delivery note / date", "ملاحظة التوصيل / التاريخ", "配送备注 / 日期", "விநியோக குறிப்பு / தேதி", "Catatan kirim / tanggal"),
        "jual_status_confirm_title" to Entry("Sahkan perubahan status?", "Confirm status change?", "تأكيد تغيير الحالة؟", "确认更改状态？", "நிலை மாற்றத்தை உறுதிப்படுத்தவா?", "Konfirmasi ubah status?"),
        "jual_new_customer" to Entry("Pelanggan Baharu", "New Customer", "عميل جديد", "新客户", "புதிய வாடிக்கையாளர்", "Pelanggan Baru"),
        "jual_save_customer" to Entry("Simpan Pelanggan", "Save Customer", "حفظ العميل", "保存客户", "வாடிக்கையாளரைச் சேமி", "Simpan Pelanggan"),
        "jual_name" to Entry("Nama", "Name", "الاسم", "姓名", "பெயர்", "Nama"),
        "jual_address" to Entry("Alamat / kawasan", "Address / area", "العنوان / المنطقة", "地址 / 区域", "முகவரி / பகுதி", "Alamat / wilayah"),
        "jual_repeat_remind" to Entry("Peringatan ulang", "Repeat reminder", "تذكير إعادة الطلب", "复购提醒", "மீண்டும் நினைவூட்டல்", "Pengingat pesan ulang"),
        "jual_order_history" to Entry("Sejarah pesanan", "Order history", "سجل الطلبات", "历史订单", "ஆர்டர் வரலாறு", "Riwayat pesanan"),
        "jual_new_product" to Entry("Produk / Stok Baharu", "New Product / Stock", "منتج / مخزون جديد", "新商品 / 库存", "புதிய தயாரிப்பு / இருப்பு", "Produk / Stok Baru"),
        "jual_save_product" to Entry("Simpan Produk", "Save Product", "حفظ المنتج", "保存商品", "தயாரிப்பைச் சேமி", "Simpan Produk"),
        "jual_product_name" to Entry("Nama produk", "Product name", "اسم المنتج", "商品名称", "தயாரிப்பு பெயர்", "Nama produk"),
        "jual_variant" to Entry("Varian", "Variant", "النوع", "规格", "வகை", "Varian"),
        "jual_cost" to Entry("Kos", "Cost", "التكلفة", "成本", "செலவு", "Modal"),
        "jual_stock" to Entry("Stok", "Stock", "المخزون", "库存", "இருப்பு", "Stok"),
        "jual_low_stock" to Entry("STOK RENDAH", "LOW STOCK", "مخزون منخفض", "库存偏低", "குறைந்த இருப்பு", "STOK MENIPIS"),

        // SATU AI screen
        "ai_subtitle" to Entry(
            "Pembantu bisnes offline-first — 6 bahasa & dialek Malaysia / Arab.",
            "Offline-first business assistant — 6 languages & Malaysian / Arabic dialects.",
            "مساعد أعمال يعمل دون إنترنت بـ 6 لغات ولهجات عربية وماليزية.",
            "离线优先商业助手 — 支持 6 种语言及马来西亚/阿拉伯方言。",
            "ஆஃப்லைன் வணிக உதவியாளர் — 6 மொழிகள் & வட்டார வழக்குகள்.",
            "Asisten bisnis offline-first — 6 bahasa & dialek Malaysia / Arab."
        ),
        "ai_offline_badge" to Entry("OFFLINE AKTIF", "OFFLINE ACTIVE", "الوضع المحلي نشط", "本地离线运行", "ஆஃப்லைன் செயல்பாடு", "OFFLINE AKTIF"),
        "ai_kill_badge" to Entry("KILL-SWITCH AKTIF", "KILL-SWITCH ACTIVE", "الإيقاف الطارئ نشط", "已启用急停开关", "நிறுத்த சுவிட்ச் செயல்", "KILL-SWITCH AKTIF"),
        "ai_bedrock_notice" to Entry(
            "AWS Bedrock dinyahaktifkan sehingga diluluskan. Tiada panggilan berbayar.",
            "AWS Bedrock is disabled pending approval. Zero paid API calls.",
            "خدمة AWS Bedrock معطلة بانتظار الموافقة. لا توجد رسوم API.",
            "AWS Bedrock 已禁用，等待批准；无任何付费 API 调用。",
            "AWS Bedrock ஒப்புதலுக்காக நிறுத்தப்பட்டுள்ளது. கட்டண அழைப்புகள் இல்லை.",
            "AWS Bedrock dinonaktifkan menunggu persetujuan. Tanpa biaya API."
        ),
        "ai_task_extract" to Entry("Ekstrak Pesanan", "Order Extract", "استخراج طلب", "提取订单", "ஆர்டர் பிரித்தெடு", "Ekstrak Pesanan"),
        "ai_task_reply" to Entry("Draf Balas", "Reply Draft", "مسودة رد", "回复草稿", "பதில் வரைவு", "Draf Balasan"),
        "ai_task_summary" to Entry("Ringkas Nota", "Note Summary", "ملخص ملاحظة", "笔记摘要", "குறிப்பு சுருக்கம்", "Ringkas Catatan"),
        "ai_task_caption" to Entry("Kapsyen Promo", "Promo Caption", "نص إعلاني", "促销文案", "விளம்பர உரை", "Caption Promo"),
        "ai_prompt_label" to Entry("Mesej pelanggan atau arahan", "Customer message or prompt", "رسالة العميل أو الطلب", "客户消息或指令", "வாடிக்கையாளர் செய்தி", "Pesan pelanggan atau perintah"),
        "ai_demo_btn" to Entry("Cuba contoh Brownies", "Try Brownies example", "جرّب مثال البراوني", "试用布朗尼示例", "பிரவுனி உதாரணம்", "Coba contoh Brownies"),
        "ai_run_btn" to Entry("Jalankan SATU AI", "Run SATU AI", "تشغيل SATU AI", "运行 SATU AI", "SATU AI இயக்கு", "Jalankan SATU AI"),
        "ai_busy" to Entry("Memproses...", "Processing...", "جارٍ المعالجة...", "处理中...", "செயலாக்குகிறது...", "Memproses..."),
        "ai_save_draft" to Entry("Simpan Draf ke Jual", "Save Draft to Sell", "حفظ المسودة للمبيعات", "存为订单草稿", "ஆர்டர் வரைவாகச் சேமி", "Simpan Draf ke Jual"),
        "ai_confirm_draft_title" to Entry("Simpan sebagai draf pesanan?", "Save as draft order?", "حفظ كمسودة طلب؟", "保存为订单草稿？", "ஆர்டர் வரைவாகச் சேமிக்கவா?", "Simpan sebagai draf pesanan?"),
        "ai_draft_saved_banner" to Entry("Draf pesanan disimpan ke Jual.", "Draft order saved to Sell.", "تم حفظ مسودة الطلب.", "订单草稿已保存至销售。", "ஆர்டர் வரைவு சேமிக்கப்பட்டது.", "Draf pesanan disimpan ke Jual."),
        "ai_result_title" to Entry("Keputusan", "Result", "النتيجة", "结果", "முடிவு", "Hasil"),

        // Settings screen
        "settings_subtitle" to Entry(
            "SATU 2.0.0-alpha.2 · Local-first & PDPA-oriented",
            "SATU 2.0.0-alpha.2 · Local-first & PDPA-oriented",
            "SATU 2.0.0-alpha.2 · محلي أولاً وموافق لخصوصية البيانات",
            "SATU 2.0.0-alpha.2 · 本地优先与隐私保护",
            "SATU 2.0.0-alpha.2 · உள்ளூர் சேமிப்பு & தனியுரிமை",
            "SATU 2.0.0-alpha.2 · Lokal utama & berorientasi privasi"
        ),
        "settings_theme_title" to Entry("Paparan & Tema", "Appearance & Theme", "المظهر والسمة", "外观与主题", "தோற்றம் & தீம்", "Tampilan & Tema"),
        "settings_theme_system" to Entry("Sistem", "System", "النظام", "跟随系统", "அமைப்பு", "Sistem"),
        "settings_theme_light" to Entry("Cerah", "Light", "فاتح", "浅色", "வெளிச்சம்", "Terang"),
        "settings_theme_dark" to Entry("Gelap", "Dark", "داكن", "深色", "இருள்", "Gelap"),
        "settings_lang_title" to Entry("Bahasa aplikasi (6 bahasa aktif)", "App language (all 6 active)", "لغة التطبيق (6 لغات مفعلة)", "应用语言（全部 6 种已启用）", "பயன்பாட்டு மொழி (6 செயல்)", "Bahasa aplikasi (6 aktif)"),
        "settings_profile_title" to Entry("Profil Perniagaan", "Business Profile", "الملف التجاري", "商家资料", "வணிக சுயவிவரம்", "Profil Bisnis"),
        "settings_biz_name" to Entry("Nama perniagaan", "Business name", "اسم النشاط التجاري", "店铺名称", "வணிகப் பெயர்", "Nama usaha"),
        "settings_owner" to Entry("Pemilik", "Owner", "المالك", "负责人", "உரிமையாளர்", "Pemilik"),
        "settings_ssm" to Entry("No. SSM (pilihan)", "SSM No. (optional)", "رقم السجل التجاري", "注册号（选填）", "SSM எண்", "Nomor Usaha (opsional)"),
        "settings_payment" to Entry("Kaedah bayaran (DuitNow / Bank)", "Payment details (DuitNow / Bank)", "بيانات الدفع", "收款方式（DuitNow / 银行）", "கட்டண விவரம்", "Metode bayar (Bank / QR)"),
        "settings_backup_title" to Entry("Sandaran & Eksport", "Backup & Export", "النسخ الاحتياطي والتصدير", "备份与导出", "காப்பு & ஏற்றுமதி", "Cadangan & Ekspor"),
        "settings_export_json" to Entry("Eksport JSON", "Export JSON", "تصدير JSON", "导出 JSON", "JSON ஏற்றுமதி", "Ekspor JSON"),
        "settings_import_json" to Entry("Pulih JSON", "Restore JSON", "استعادة JSON", "恢复 JSON", "JSON மீட்டெடு", "Pulihkan JSON"),
        "settings_export_csv" to Entry("Eksport CSV Jualan", "Export Sales CSV", "تصدير المبيعات CSV", "导出销售 CSV", "விற்பனை CSV ஏற்றுமதி", "Ekspor CSV Penjualan"),
        "settings_flags_title" to Entry("Kawalan Ciri & Langganan (Alpha)", "Feature Controls & Plan (Alpha)", "إدارة المزايا والخطة", "功能开关与方案", "அம்சக் கட்டுப்பாடு", "Kontrol Fitur & Paket"),
        "settings_flags_desc" to Entry(
            "Pelan semasa: Percuma (Offline-First). Semua ciri awan/berbayar dinyahaktifkan.",
            "Current plan: Free (Offline-First). All cloud/paid features are disabled.",
            "الخطة الحالية: مجانية (دون إنترنت). كافة المزايا السحابية معطلة.",
            "当前方案：免费（离线优先）。所有云端及付费功能已禁用。",
            "தற்போதைய திட்டம்: இலவசம். கிளவுட் அம்சங்கள் நிறுத்தப்பட்டுள்ளன.",
            "Paket saat ini: Gratis (Offline-First). Semua fitur cloud/berbayar nonaktif."
        ),
        "settings_kill_switch" to Entry("Global AI Kill-Switch (Pengasas)", "Global AI Kill-Switch (Founder)", "إيقاف الذكاء الاصطناعي الشامل", "全局 AI 急停开关", "உலகளாவிய AI நிறுத்தி", "Kill-Switch AI Global"),
        "settings_privacy_title" to Entry("Privasi, PDPA & Padam Data", "Privacy, PDPA & Delete Data", "الخصوصية وحذف البيانات", "隐私与删除数据", "தனியுரிமை & தரவு நீக்கம்", "Privasi & Hapus Data"),
        "settings_privacy_desc" to Entry(
            "Semua data disimpan pada peranti ini sahaja (android:allowBackup=false).",
            "All records remain on this device only (android:allowBackup=false).",
            "تُحفظ جميع السجلات على هذا الجهاز فقط.",
            "所有记录仅保存在本机。",
            "அனைத்து பதிவுகளும் இந்த சாதனத்தில் மட்டுமே சேமிக்கப்படும்.",
            "Semua data disimpan di perangkat ini saja."
        ),
        "settings_wipe_btn" to Entry("Padam Data SATU Tempatan Sahaja", "Delete Local SATU Data Only", "حذف بيانات SATU المحلية فقط", "仅清除本机 SATU 数据", "உள்ளூர் SATU தரவை நீக்கு", "Hapus Data SATU Lokal Saja"),
        "settings_wipe_confirm_title" to Entry("Padam rekod SATU tempatan?", "Delete local SATU records?", "حذف سجلات SATU المحلية؟", "确认清除本机 SATU 数据？", "உள்ளூர் SATU பதிவுகளை நீக்கவா?", "Hapus catatan SATU lokal?"),
        "settings_wipe_confirm_body" to Entry(
            "Tindakan ini hanya memadam data SATU tempatan tanpa menjejaskan identiti TGPU kongsi.",
            "This deletes only local SATU records without affecting any shared TGPU identity.",
            "يؤدي هذا لحذف سجلات SATU المحلية فقط دون التأثير على هوية TGPU.",
            "此操作仅删除本机 SATU 记录，不会影响共享 TGPU 身份。",
            "இது உள்ளூர் SATU பதிவுகளை மட்டுமே நீக்கும்.",
            "Ini hanya menghapus catatan SATU lokal tanpa mengubah akun TGPU."
        ),
        "settings_support_title" to Entry("Bantuan & Maklum Balas", "Help & Feedback", "المساعدة والملاحظات", "帮助与反馈", "உதவி & கருத்து", "Bantuan & Masukan"),
        "settings_email_btn" to Entry("Emel TGPU", "Email TGPU", "مراسلة TGPU", "邮件联系 TGPU", "TGPU மின்னஞ்சல்", "Email TGPU"),
        "settings_web_btn" to Entry("Laman Web", "Website", "الموقع الإلكتروني", "官方网站", "இணையதளம்", "Situs Web"),
        "settings_fonts_note" to Entry(
            "Fon: Noto Kufi Arabic (400–700), Noto Sans SC, Noto Sans Tamil, Outfit, Plus Jakarta Sans (OFL).",
            "Fonts: Noto Kufi Arabic (400–700), Noto Sans SC, Noto Sans Tamil, Outfit, Plus Jakarta Sans (OFL).",
            "الخطوط: Noto Kufi Arabic (400–700)، Noto Sans SC، Noto Sans Tamil.",
            "字体：Noto Kufi Arabic、Noto Sans SC、Noto Sans Tamil（OFL 授权）。",
            "எழுத்துருக்கள்: Noto Kufi Arabic, Noto Sans SC, Noto Sans Tamil (OFL).",
            "Font: Noto Kufi Arabic (400–700), Noto Sans SC, Noto Sans Tamil (OFL)."
        ),
        "settings_status_pending" to Entry("Menunggu", "Pending", "بانتظار الموافقة", "待批准", "நிலுவை", "Menunggu"),
        "settings_status_off" to Entry("Nyahaktif", "Disabled", "معطّل", "已禁用", "முடக்கம்", "Nonaktif"),
        "settings_status_on" to Entry("Aktif", "Active", "مفعّل", "已启用", "செயல்", "Aktif"),
        "banner_backup_exported" to Entry("Sandaran JSON v3 berjaya dieksport.", "JSON v3 backup exported.", "تم تصدير النسخة الاحتياطية.", "已导出 JSON v3 备份。", "JSON காப்பு ஏற்றுமதி செய்யப்பட்டது.", "Cadangan JSON v3 diekspor."),
        "banner_csv_exported" to Entry("CSV jualan berjaya dieksport.", "Sales CSV exported.", "تم تصدير ملف CSV.", "已导出销售 CSV。", "CSV ஏற்றுமதி செய்யப்பட்டது.", "CSV penjualan diekspor."),
        "banner_backup_restored" to Entry("Sandaran berjaya dipulihkan.", "Backup restored.", "تمت استعادة النسخة الاحتياطية.", "备份已恢复。", "காப்பு மீட்டெடுக்கப்பட்டது.", "Cadangan dipulihkan."),
        "banner_storage_blocked" to Entry("Operasi storan tempatan tidak dapat disahkan. Semak atau pulihkan sandaran sebelum meneruskan.", "Local storage could not be verified. Review or explicitly restore a backup before continuing.", "تعذر التحقق من التخزين المحلي. راجع النسخة الاحتياطية أو استعدها قبل المتابعة.", "本地存储未能验证。请检查或明确恢复备份后继续。", "உள்ளூர் சேமிப்பை உறுதிப்படுத்த முடியவில்லை. காப்பைச் சரிபார்த்து அல்லது மீட்டெடுக்கவும்.", "Penyimpanan lokal tidak dapat diverifikasi. Periksa atau pulihkan cadangan sebelum melanjutkan."),
        "banner_export_failed" to Entry("Eksport gagal. Fail belum disahkan disimpan.", "Export failed. File save not verified.", "فشل التصدير. لم يتم التحقق من حفظ الملف.", "导出失败，尚未确认文件已保存。", "ஏற்றுமதி தோல்வியடைந்தது. கோப்பு சேமிப்பு உறுதி செய்யப்படவில்லை.", "Ekspor gagal. Penyimpanan file belum terverifikasi."),
        "settings_restore_confirm_title" to Entry("Gantikan rekod SATU tempatan?", "Replace local SATU records?", "استبدال سجلات SATU المحلية؟", "替换本机 SATU 记录？", "உள்ளூர் SATU பதிவுகளை மாற்றவா?", "Ganti catatan SATU lokal?"),
        "settings_restore_confirm_body" to Entry("Sandaran yang dipilih akan menggantikan rekod tempatan. Eksport rekod semasa dahulu jika diperlukan.", "The selected backup will replace local records. Export your current records first if needed.", "ستستبدل النسخة المختارة السجلات المحلية. صدّر سجلاتك الحالية أولاً عند الحاجة.", "所选备份将替换本机记录。如有需要，请先导出当前记录。", "தேர்ந்தெடுத்த காப்பு உள்ளூர் பதிவுகளை மாற்றும். தேவைப்பட்டால் தற்போதைய பதிவுகளை முதலில் ஏற்றுமதி செய்யவும்.", "Cadangan pilihan akan mengganti catatan lokal. Ekspor catatan saat ini dahulu jika perlu."),
        "ai_missing_draft" to Entry("Sahkan item, kuantiti dan harga seunit sebelum menyimpan draf.", "Confirm the item, quantity and unit price before saving the draft.", "أكد الصنف والكمية وسعر الوحدة قبل حفظ المسودة.", "保存草稿前请确认商品、数量和单价。", "வரைவைச் சேமிக்கும் முன் பொருள், அளவு மற்றும் அலகு விலையை உறுதிசெய்யவும்.", "Konfirmasi item, jumlah dan harga satuan sebelum menyimpan draf."),
        "ai_confirm_date_generic" to Entry("Sahkan tarikh penghantaran.", "Confirm the delivery date.", "أكد تاريخ التسليم.", "请确认配送日期。", "விநியோகத் தேதியை உறுதிப்படுத்தவும்.", "Konfirmasi tanggal pengiriman."),
        "docs_pdf_failed" to Entry("PDF lengkap belum dapat dihasilkan. Kongsi teks penuh atau pendekkan dokumen.", "A complete PDF could not be generated. Share the full text or shorten the document.", "تعذر إنشاء ملف PDF كامل. شارك النص الكامل أو اختصر المستند.", "无法生成完整 PDF。请分享完整文本或缩短单据。", "முழுமையான PDF உருவாக்க முடியவில்லை. முழு உரையைப் பகிரவும் அல்லது ஆவணத்தைக் குறைக்கவும்.", "PDF lengkap tidak dapat dibuat. Bagikan teks lengkap atau persingkat dokumen."),
        "entry_invalid_values" to Entry("Semak nilai sebelum menyimpan.", "Review the values before saving.", "راجع القيم قبل الحفظ.", "保存前请检查数值。", "சேமிக்கும் முன் மதிப்புகளைச் சரிபார்க்கவும்.", "Periksa nilai sebelum menyimpan."),
        "calc_invalid_inputs" to Entry("Semak nilai dan kuantiti sebelum membuat dokumen.", "Review values and quantity before creating a document.", "راجع القيم والكمية قبل إنشاء المستند.", "创建单据前请检查金额和数量。", "ஆவணம் உருவாக்கும் முன் மதிப்புகளையும் அளவையும் சரிபார்க்கவும்.", "Periksa nilai dan jumlah sebelum membuat dokumen."),
        "banner_wiped" to Entry("Rekod SATU tempatan telah dipadam.", "Local SATU records deleted.", "تم حذف سجلات SATU المحلية.", "已清除本机 SATU 记录。", "உள்ளூர் பதிவுகள் நீக்கப்பட்டன.", "Data SATU lokal dihapus.")
    )

    val allKeys: Set<String> get() = catalog.keys

    fun get(key: String, lang: AppLanguage): String =
        catalog[key]?.of(lang) ?: key
}
