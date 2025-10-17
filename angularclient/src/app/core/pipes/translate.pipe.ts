import { Pipe, PipeTransform, OnDestroy } from '@angular/core';
import { TranslationService } from '../service/translation-service';
import { Subscription } from 'rxjs';

@Pipe({
  name: 'translate',
  pure: false 
})
export class TranslatePipe implements PipeTransform, OnDestroy {
  private subscription: Subscription;
  private lastKey: string = '';
  private lastValue: string = '';
  private lastLanguage: string = '';

  constructor(private translationService: TranslationService) {
    this.subscription = this.translationService.currentLanguage$.subscribe((language) => {
      // Clear cache when language changes
      if (this.lastLanguage !== language) {
        this.lastLanguage = language;
        this.lastKey = '';
        this.lastValue = '';
      }
    });
  }

  transform(key: string, params?: any[]): string {
    const currentLanguage = this.translationService.getCurrentLanguage();
    
    // Update translation if key changed OR language changed
    if (this.lastKey !== key || this.lastLanguage !== currentLanguage) {
      this.lastKey = key;
      this.lastLanguage = currentLanguage;
      this.lastValue = this.translationService.translate(key, params);
    }
    
    return this.lastValue;
  }

  ngOnDestroy(): void {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }
}