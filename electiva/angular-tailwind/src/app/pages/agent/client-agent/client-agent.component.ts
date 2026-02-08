import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-client-agent',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="space-y-6">
      <!-- Header Section -->
      <div class="bg-gradient-to-r from-brand-500 to-success-500 dark:from-brand-600 dark:to-success-600 rounded-lg shadow-theme-lg p-6 md:p-8">
        <div class="flex items-start justify-between">
          <div>
            <h1 class="text-3xl md:text-4xl font-bold text-white mb-2">Agente de Soporte</h1>
            <p class="text-white/90">Asistencia inteligente disponible 24/7</p>
          </div>
          <div class="w-16 h-16 bg-white/20 rounded-lg flex items-center justify-center backdrop-blur-sm">
            <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18.364 5.636l-3.536 3.536m0 5.656l3.536 3.536M9.172 9.172L5.636 5.636m3.536 9.192l-3.536 3.536M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-5 0a4 4 0 11-8 0 4 4 0 018 0z"></path>
            </svg>
          </div>
        </div>
      </div>

      <!-- Layout: Chat in left column, right area reserved for products -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- Left: Chat Box (fixed area) -->
        <div class="lg:col-span-1">
          <div class="bg-white dark:bg-gray-800 rounded-lg shadow-theme-lg border border-gray-200 dark:border-gray-700 overflow-hidden flex flex-col h-[640px]">
            <div class="px-6 py-4 border-b border-gray-200 dark:border-gray-700 bg-gradient-to-r from-brand-50 to-success-50">
              <h2 class="text-lg font-semibold text-gray-800 dark:text-white">Chat en Vivo</h2>
              <p class="text-xs text-gray-600 dark:text-gray-400 mt-1">Usa este chat para solicitar productos o información.</p>
            </div>

            <div class="flex-1 overflow-y-auto custom-scrollbar p-6 space-y-4">
              <!-- Placeholder conversation entries (static) -->
              <div class="flex gap-3">
                <div class="w-8 h-8 rounded-full bg-brand-100 dark:bg-brand-500/20 flex items-center justify-center">
                  <svg class="w-4 h-4 text-brand-600 dark:text-brand-400" fill="currentColor" viewBox="0 0 20 20"><path d="M2 11a1 1 0 011-1h2a1 1 0 011 1v5a1 1 0 01-1 1H3a1 1 0 01-1-1v-5z"></path></svg>
                </div>
                <div>
                  <p class="text-xs text-gray-500 dark:text-gray-400 font-medium mb-1">Agente FarmAsync</p>
                  <div class="bg-gray-50 dark:bg-gray-700 rounded-lg px-4 py-2 max-w-xs">
                    <p class="text-sm text-gray-800 dark:text-white">¿Qué producto buscas?</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="border-t border-gray-200 dark:border-gray-700 p-4">
              <div class="flex gap-2">
                <input type="text" placeholder="Escribe tu búsqueda..." class="flex-1 px-4 py-2 rounded-lg border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-800 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-brand-500" />
                <button class="px-4 py-2 rounded-lg bg-brand-500 text-white font-medium hover:bg-brand-600 transition-colors">Enviar</button>
              </div>
            </div>
          </div>
        </div>

        <!-- Right: Area reserved for product results (empty for now) -->
        <div class="lg:col-span-2">
          <div id="product-area" class="h-[640px] rounded-lg border-2 border-dashed border-gray-200 dark:border-gray-700 bg-transparent flex items-center justify-center">
            <div class="text-center text-gray-400">
              <p class="font-medium">Área para mostrar productos</p>
              <p class="text-sm">Aquí se cargarán los productos cuando el chat o la búsqueda los genere.</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
})
export class ClientAgentComponent {}
