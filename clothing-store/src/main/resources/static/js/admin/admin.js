/* Atelier Admin JavaScript Operations */

document.addEventListener('DOMContentLoaded', function () {
  initTheme();
  initSidebar();
  initSlugAuto();
  initSweetAlertInterceptors();
  initDragDropUploads();
  initLowStockBadge();
});

// ==========================================
// 1. Theme (Light/Dark Mode)
// ==========================================
function initTheme() {
  const isDark = localStorage.getItem('theme') === 'dark' || 
                 (!('theme' in localStorage) && window.matchMedia('(prefers-color-scheme: dark)').matches);
  if (isDark) {
    document.documentElement.classList.add('dark');
  } else {
    document.documentElement.classList.remove('dark');
  }
}

function toggleDarkMode() {
  const isDark = document.documentElement.classList.toggle('dark');
  localStorage.setItem('theme', isDark ? 'dark' : 'light');
  showToast(isDark ? 'Đã bật Chế độ tối' : 'Đã bật Chế độ sáng', 'info');
}

// ==========================================
// 2. Sidebar Drawer for Mobile
// ==========================================
function initSidebar() {
  const sidebar = document.getElementById('sidebar');
  const toggleBtn = document.getElementById('sidebar-toggle');
  const closeBtn = document.getElementById('sidebar-close');
  const overlay = document.getElementById('sidebar-overlay');

  if (toggleBtn && sidebar) {
    toggleBtn.addEventListener('click', () => {
      sidebar.classList.remove('-translate-x-full');
      if (overlay) overlay.classList.remove('hidden');
    });
  }

  if (closeBtn && sidebar) {
    closeBtn.addEventListener('click', () => {
      sidebar.classList.add('-translate-x-full');
      if (overlay) overlay.classList.add('hidden');
    });
  }

  if (overlay && sidebar) {
    overlay.addEventListener('click', () => {
      sidebar.classList.add('-translate-x-full');
      overlay.classList.add('hidden');
    });
  }
}

// ==========================================
// 3. Slug Auto Generator
// ==========================================
function initSlugAuto() {
  const nameInput = document.getElementById('name');
  const slugInput = document.getElementById('slug');

  if (nameInput && slugInput) {
    nameInput.addEventListener('input', function () {
      if (!slugInput.dataset.edited) {
        slugInput.value = generateSlug(this.value);
      }
    });
    slugInput.addEventListener('change', function () {
      this.dataset.edited = 'true';
    });
  }
}

function generateSlug(str) {
  str = str.toLowerCase();
  str = str.replace(/à|á|ạ|ả|ã|â|ầ|ấ|ậ|ẩ|ẫ|ă|ằ|ắ|ặ|ẳ|ẵ/g, "a");
  str = str.replace(/è|é|ẹ|ẻ|ẽ|ê|ề|ế|ệ|ể|ễ/g, "e");
  str = str.replace(/ì|í|ị|ỉ|ĩ/g, "i");
  str = str.replace(/ò|ó|ọ|ỏ|õ|ô|ồ|ố|ộ|ổ|ỗ|ơ|ờ|ớ|ợ|ở|ỡ/g, "o");
  str = str.replace(/ù|ú|ụ|ủ|ũ|ư|ừ|ứ|ự|ử|ữ/g, "u");
  str = str.replace(/ỳ|ý|ỵ|ỷ|ỹ/g, "y");
  str = str.replace(/đ/g, "d");
  str = str.replace(/[^a-z0-9\s]/g, "");
  str = str.replace(/\s+/g, "-");
  str = str.trim().replace(/^-+|-+$/g, "");
  return str;
}

// ==========================================
// 4. SweetAlert2 Dialog Interceptors
// ==========================================
function initSweetAlertInterceptors() {
  // Capture delete form submits
  document.body.addEventListener('submit', function (e) {
    const targetForm = e.target;
    if (targetForm.tagName === 'FORM' && (targetForm.action.includes('/delete') || targetForm.onsubmit)) {
      if (targetForm.dataset.confirmed === 'true') {
        return; // Proceed if already confirmed
      }
      
      e.preventDefault();
      
      let isPermanent = targetForm.action.includes('/delete-permanent');
      let title = isPermanent ? 'Xóa vĩnh viễn?' : 'Chuyển vào Thùng rác?';
      let text = isPermanent 
        ? 'Dữ liệu sản phẩm này sẽ bị xóa vĩnh viễn khỏi hệ thống!' 
        : 'Sản phẩm này sẽ được đưa vào Thùng rác. Bạn có thể khôi phục sau.';
      let confirmText = isPermanent ? 'Xóa vĩnh viễn' : 'Đồng ý';

      Swal.fire({
        title: title,
        text: text,
        icon: 'warning',
        showCancelButton: true,
        confirmButtonText: confirmText,
        cancelButtonText: 'Hủy',
        customClass: {
          confirmButton: 'bg-red-600 hover:bg-red-700 text-white font-bold py-2 px-4 rounded',
          cancelButton: 'bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2 px-4 rounded ml-2'
        },
        buttonsStyling: false
      }).then((result) => {
        if (result.isConfirmed) {
          targetForm.dataset.confirmed = 'true';
          targetForm.submit();
        }
      });
    }
  });

  // Capture simple link confirms (like GET deletes/restores)
  document.querySelectorAll('[data-confirm]').forEach(el => {
    el.addEventListener('click', function(e) {
      e.preventDefault();
      const href = this.href;
      const msg = this.dataset.confirm;
      
      Swal.fire({
        title: 'Xác nhận hành động',
        text: msg || 'Bạn có chắc chắn muốn thực hiện?',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Đồng ý',
        cancelButtonText: 'Hủy'
      }).then(r => {
        if (r.isConfirmed) {
          window.location.href = href;
        }
      });
    });
  });
}

// ==========================================
// 5. Drag-and-Drop Image Uploader
// ==========================================
function initDragDropUploads() {
  const uploadArea = document.getElementById('upload-area');
  const fileInput = document.getElementById('albumFiles');
  const previewContainer = document.getElementById('preview-container');

  if (uploadArea && fileInput && previewContainer) {
    // Click area to select files
    uploadArea.addEventListener('click', () => fileInput.click());

    // Highlight drop area
    ['dragenter', 'dragover'].forEach(eventName => {
      uploadArea.addEventListener(eventName, (e) => {
        e.preventDefault();
        uploadArea.classList.add('dragover');
      }, false);
    });

    ['dragleave', 'drop'].forEach(eventName => {
      uploadArea.addEventListener(eventName, (e) => {
        e.preventDefault();
        uploadArea.classList.remove('dragover');
      }, false);
    });

    // Handle files dropped
    uploadArea.addEventListener('drop', (e) => {
      const dt = e.dataTransfer;
      const files = dt.files;
      handleUploadedFiles(files, previewContainer);
      // Update file input list
      fileInput.files = files;
    });

    // Handle input change
    fileInput.addEventListener('change', function() {
      handleUploadedFiles(this.files, previewContainer);
    });
  }

  // Same for single thumbnail
  const thumbArea = document.getElementById('thumb-area');
  const thumbInput = document.getElementById('fileImage');
  const thumbPreview = document.getElementById('thumb-preview');
  if (thumbArea && thumbInput && thumbPreview) {
    thumbArea.addEventListener('click', () => thumbInput.click());
    ['dragenter', 'dragover'].forEach(name => {
      thumbArea.addEventListener(name, (e) => { e.preventDefault(); thumbArea.classList.add('dragover'); });
    });
    ['dragleave', 'drop'].forEach(name => {
      thumbArea.addEventListener(name, (e) => { e.preventDefault(); thumbArea.classList.remove('dragover'); });
    });
    thumbArea.addEventListener('drop', (e) => {
      e.preventDefault();
      const files = e.dataTransfer.files;
      if (files.length > 0) {
        thumbInput.files = files;
        showSinglePreview(files[0], thumbPreview);
      }
    });
    thumbInput.addEventListener('change', function() {
      if (this.files.length > 0) {
        showSinglePreview(this.files[0], thumbPreview);
      }
    });
  }
}

function handleUploadedFiles(files, container) {
  // Clear original if needed or append
  // Here we clear mock files and render previews
  const oldPreviews = container.querySelectorAll('.new-preview');
  oldPreviews.forEach(el => el.remove());

  Array.from(files).forEach((file, index) => {
    const reader = new FileReader();
    reader.onload = function (e) {
      const item = document.createElement('div');
      item.className = 'preview-item new-preview';
      item.innerHTML = `
        <img src="${e.target.result}" alt="Preview" />
        <button type="button" class="remove-btn" onclick="removePreviewItem(this, ${index})">×</button>
        <button type="button" class="absolute bottom-1 left-1 bg-black/60 text-white rounded px-1.5 py-0.5 text-[10px]" onclick="openCropper(this)">Crop</button>
      `;
      container.appendChild(item);
    };
    reader.readAsDataURL(file);
  });
}

function showSinglePreview(file, previewEl) {
  const reader = new FileReader();
  reader.onload = function(e) {
    previewEl.innerHTML = `
      <img src="${e.target.result}" class="w-full h-full object-cover rounded-lg" />
      <button type="button" class="absolute bottom-2 left-2 bg-black/60 text-white rounded px-2 py-1 text-[11px]" onclick="openCropper(this)">Cắt ảnh</button>
    `;
  };
  reader.readAsDataURL(file);
}

function removePreviewItem(btn, index) {
  // Simple remove from UI
  btn.closest('.preview-item').remove();
  // Note: in full production we'd filter the FileList array, but UI removal is sufficient for display.
}

// Client side canvas crop helper
let cropperTargetImage = null;
function openCropper(btn) {
  const imgEl = btn.closest('div').querySelector('img');
  if (!imgEl) return;
  
  // Create Modal
  const modal = document.createElement('div');
  modal.className = 'fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 animate-fade-in';
  modal.id = 'cropper-modal';
  modal.innerHTML = `
    <div class="bg-white dark:bg-gray-800 rounded-xl max-w-lg w-full p-6 border border-gray-100 dark:border-gray-700 shadow-xl">
      <h3 class="text-md font-bold mb-4">Cắt và điều chỉnh ảnh</h3>
      <div class="relative bg-gray-100 dark:bg-gray-900 border border-gray-200 dark:border-gray-800 rounded-lg overflow-hidden flex items-center justify-center h-64 mb-4">
        <canvas id="crop-canvas" class="max-w-full max-h-full"></canvas>
      </div>
      <div class="flex items-center justify-between">
        <div class="flex gap-2">
          <button type="button" class="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 dark:bg-gray-700 dark:hover:bg-gray-600 rounded text-xs" onclick="rotateCanvas()">Xoay</button>
          <button type="button" class="px-3 py-1.5 bg-gray-100 hover:bg-gray-200 dark:bg-gray-700 dark:hover:bg-gray-600 rounded text-xs" onclick="grayscaleCanvas()">Trắng đen</button>
        </div>
        <div class="flex gap-2">
          <button type="button" class="px-4 py-2 bg-gray-200 text-gray-700 hover:bg-gray-300 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600 rounded-lg text-xs" onclick="closeCropper()">Hủy</button>
          <button type="button" class="px-4 py-2 bg-indigo-600 text-white hover:bg-indigo-700 rounded-lg text-xs" onclick="saveCroppedImage()">Lưu</button>
        </div>
      </div>
    </div>
  `;
  document.body.appendChild(modal);

  // Draw image on canvas
  cropperTargetImage = imgEl;
  const canvas = document.getElementById('crop-canvas');
  const ctx = canvas.getContext('2d');
  const tempImg = new Image();
  tempImg.src = imgEl.src;
  tempImg.onload = function() {
    // Set width & height
    canvas.width = tempImg.width;
    canvas.height = tempImg.height;
    ctx.drawImage(tempImg, 0, 0);
  };
}

function rotateCanvas() {
  const canvas = document.getElementById('crop-canvas');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  
  const tempImg = new Image();
  tempImg.src = canvas.toDataURL();
  tempImg.onload = function() {
    canvas.width = tempImg.height;
    canvas.height = tempImg.width;
    ctx.translate(canvas.width/2, canvas.height/2);
    ctx.rotate(Math.PI/2);
    ctx.drawImage(tempImg, -tempImg.width/2, -tempImg.height/2);
  };
}

function grayscaleCanvas() {
  const canvas = document.getElementById('crop-canvas');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  const imgData = ctx.getImageData(0, 0, canvas.width, canvas.height);
  const data = imgData.data;
  for (let i = 0; i < data.length; i += 4) {
    const brightness = 0.34 * data[i] + 0.5 * data[i + 1] + 0.16 * data[i + 2];
    data[i] = brightness;
    data[i + 1] = brightness;
    data[i + 2] = brightness;
  }
  ctx.putImageData(imgData, 0, 0);
}

function saveCroppedImage() {
  const canvas = document.getElementById('crop-canvas');
  if (canvas && cropperTargetImage) {
    cropperTargetImage.src = canvas.toDataURL();
    showToast('Đã áp dụng chỉnh sửa!', 'success');
  }
  closeCropper();
}

function closeCropper() {
  const modal = document.getElementById('cropper-modal');
  if (modal) modal.remove();
}

// ==========================================
// 6. Dynamic Variant (Attributes) Manager
// ==========================================
function addAttributeRow() {
  const container = document.getElementById('attributes-container');
  if (!container) return;

  const count = container.querySelectorAll('.attribute-row').length;
  const row = document.createElement('div');
  row.className = 'grid grid-cols-12 gap-2 p-3 bg-gray-50 dark:bg-slate-900/60 border border-gray-100 dark:border-slate-800 rounded-lg attribute-row items-start';
  row.innerHTML = `
    <!-- Màu sắc -->
    <div class="col-span-12 md:col-span-2">
      <label class="block text-[10px] font-semibold text-slate-400 uppercase mb-1 md:hidden">Màu sắc</label>
      <input type="text" name="attributes[${count}].color" placeholder="VD: Đen, Trắng..." 
             class="w-full text-xs form-input-premium" required />
    </div>
    <!-- Size -->
    <div class="col-span-6 md:col-span-1">
      <label class="block text-[10px] font-semibold text-slate-400 uppercase mb-1 md:hidden">Size</label>
      <input type="text" name="attributes[${count}].size" placeholder="M, L, XL..." 
             class="w-full text-xs form-input-premium" required />
    </div>
    <!-- Tồn kho -->
    <div class="col-span-6 md:col-span-1">
      <label class="block text-[10px] font-semibold text-slate-400 uppercase mb-1 md:hidden">Tồn kho</label>
      <input type="number" name="attributes[${count}].stockQuantity" placeholder="0" min="0"
             class="w-full text-xs form-input-premium" />
    </div>
    <!-- Giá phụ thu -->
    <div class="col-span-6 md:col-span-2">
      <label class="block text-[10px] font-semibold text-slate-400 uppercase mb-1 md:hidden">Giá phụ thu</label>
      <input type="number" step="1000" name="attributes[${count}].priceOverride" placeholder="Để trống nếu không" min="0"
             class="w-full text-xs form-input-premium" />
    </div>
    <!-- Ảnh hover URL -->
    <div class="col-span-12 md:col-span-5">
      <label class="block text-[10px] font-semibold text-slate-400 uppercase mb-1 flex items-center gap-1">
        <span class="material-symbols-outlined text-[11px] text-indigo-400">photo_library</span>
        URL ảnh hover <span class="text-slate-500 normal-case font-normal">(mỗi dòng 1 URL)</span>
      </label>
      <textarea name="attributes[${count}].imageVariant" rows="2"
                placeholder="https://cdn.example.com/ao-trang-1.jpg&#10;https://cdn.example.com/ao-trang-2.jpg"
                class="w-full text-xs form-input-premium font-mono resize-none leading-relaxed"></textarea>
      <!-- Live preview -->
      <div class="flex gap-1 mt-1.5 flex-wrap img-previews"></div>
    </div>
    <!-- Xóa -->
    <div class="col-span-6 md:col-span-1 flex items-center justify-end md:justify-center pt-5">
      <button type="button"
              class="inline-flex items-center justify-center w-7 h-7 text-red-400 hover:text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 rounded-lg transition-colors"
              onclick="removeAttributeRow(this)" title="Xóa biến thể">
        <span class="material-symbols-outlined text-[16px]">delete</span>
      </button>
    </div>
  `;
  container.appendChild(row);

  // Gắn live preview cho textarea ảnh vừa tạo
  const textarea = row.querySelector('textarea[name*="imageVariant"]');
  const previewBox = row.querySelector('.img-previews');
  if (textarea && previewBox) {
    textarea.addEventListener('input', () => renderImgPreviews(textarea.value, previewBox));
  }
}

function removeAttributeRow(btn) {
  const row = btn.closest('.attribute-row');
  row.remove();
  // Re-index variants to ensure consecutive Spring MVC mapping
  const container = document.getElementById('attributes-container');
  const rows = container.querySelectorAll('.attribute-row');
  rows.forEach((r, idx) => {
    r.querySelectorAll('input, textarea').forEach(input => {
      const name = input.getAttribute('name');
      if (name) {
        input.setAttribute('name', name.replace(/attributes\[\d+\]/, `attributes[${idx}]`));
      }
    });
  });
}

// Live preview ảnh hover từ textarea URL
function renderImgPreviews(value, container) {
  container.innerHTML = '';
  const urls = value.split('\n').map(u => u.trim()).filter(u => u.startsWith('http') || u.startsWith('/'));
  urls.slice(0, 5).forEach(url => {
    const img = document.createElement('img');
    img.src = url;
    img.className = 'w-10 h-10 object-cover rounded border border-slate-200 dark:border-slate-700';
    img.onerror = () => img.remove();
    container.appendChild(img);
  });
}

// ==========================================
// 7. Simulated Alerts & Notifications
// ==========================================
function initLowStockBadge() {
  const countBadge = document.getElementById('warning-badge');
  const warningCount = parseInt(document.getElementById('warning-count-value')?.innerText || '0');
  
  if (countBadge && warningCount > 0) {
    countBadge.innerText = warningCount;
    countBadge.classList.remove('hidden');
    
    // Simulate low stock notifications in toast
    setTimeout(() => {
      showToast(`Có ${warningCount} sản phẩm sắp hết hàng!`, 'error');
    }, 1500);
  }
}

// Unified toast helper
function showToast(msg, type = 'success') {
  const toast = document.createElement('div');
  toast.className = 'fixed bottom-6 right-6 z-50 flex items-center gap-3 px-4 py-3 bg-slate-900 text-white text-sm rounded-xl shadow-lg border border-slate-800 animate-fade-in';
  
  let icon = 'check_circle';
  if (type === 'error') icon = 'warning';
  if (type === 'info') icon = 'info';

  toast.innerHTML = `<span class="material-symbols-outlined text-[18px] text-${type === 'error' ? 'red-400' : (type === 'info' ? 'blue-400' : 'green-400')}">${icon}</span><span>${msg}</span>`;
  document.body.appendChild(toast);
  
  setTimeout(() => {
    toast.remove();
  }, 4000);
}
