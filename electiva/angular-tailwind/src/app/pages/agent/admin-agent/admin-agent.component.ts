import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin-agent',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="space-y-6">
      <!-- Chat arriba (como en mockup): sección de conversación simple que genera reportes -->
      <div class="bg-white dark:bg-gray-800 rounded-lg shadow-theme-sm p-4 border border-gray-200 dark:border-gray-700">
        <div class="flex items-start gap-4">
          <div class="flex-1">
            <h2 class="text-lg font-semibold text-gray-800 dark:text-white mb-1">Chat de Administración</h2>
            <p class="text-sm text-gray-500 dark:text-gray-400">Solicita reportes y comandos; las respuestas se mostrarán como tablas a continuación.</p>

            <div class="mt-4">
              <div class="flex gap-2">
                <input type="text" placeholder="Pedir reporte o comando (ej. 'ventas hoy')" class="flex-1 px-3 py-2 rounded-lg border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900 text-sm" />
                <button class="px-3 py-2 rounded-lg bg-brand-500 text-white">Enviar</button>
              </div>
            </div>
          </div>

          <div class="w-28 text-right">
            <div class="text-xs text-gray-500 dark:text-gray-400">Estado</div>
            <div class="mt-2 inline-block px-2 py-1 rounded bg-success-50 text-success-700 text-xs">Conectado</div>
          </div>
        </div>
      </div>

      <!-- Respuestas en formato tabla (reportes) -->
      <div class="bg-white dark:bg-gray-800 rounded-lg shadow-theme-sm p-4 border border-gray-200 dark:border-gray-700">
        <h3 class="text-md font-semibold text-gray-800 dark:text-white mb-3">Reportes Generados</h3>
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left text-gray-600 dark:text-gray-300">
            <thead>
              <tr class="text-xs uppercase text-gray-400">
                <th class="px-3 py-2">Tipo</th>
                <th class="px-3 py-2">Descripción</th>
                <th class="px-3 py-2">Fecha</th>
                <th class="px-3 py-2">Valor</th>
                <th class="px-3 py-2">Acción</th>
              </tr>
            </thead>
            <tbody>
              <tr class="border-t border-gray-100 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-900">
                <td class="px-3 py-3">Ventas</td>
                <td class="px-3 py-3">Ventas totales del día</td>
                <td class="px-3 py-3">2025-11-16</td>
                <td class="px-3 py-3">$3,240.50</td>
                <td class="px-3 py-3"><button class="text-sm text-brand-600 hover:underline">Ver</button></td>
              </tr>
              <tr class="border-t border-gray-100 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-900">
                <td class="px-3 py-3">Inventario</td>
                <td class="px-3 py-3">Productos con stock bajo</td>
                <td class="px-3 py-3">2025-11-16</td>
                <td class="px-3 py-3">7 ítems</td>
                <td class="px-3 py-3"><button class="text-sm text-brand-600 hover:underline">Exportar</button></td>
              </tr>
              <tr class="border-t border-gray-100 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-900">
                <td class="px-3 py-3">Pedidos</td>
                <td class="px-3 py-3">Pedidos pendientes por procesar</td>
                <td class="px-3 py-3">2025-11-16</td>
                <td class="px-3 py-3">12</td>
                <td class="px-3 py-3"><button class="text-sm text-brand-600 hover:underline">Ver</button></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ...terminal section removed as per mockup... -->
    </div>
  `,
})
export class AdminAgentComponent {}
