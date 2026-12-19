package ozpasyazilim.utils.fiLogs;

/**
 * xxFE - Front End için
 *
 */
public enum FiMetaLogType {
  INFOFE, INFOBACK,
  LOG,
  WARN, WARNBACK,
  /**
   * Error Türleri
   */
  ERROR, ERRORFE, ERRBACK
  , ALERT,
  /**
   * Front-End'e uyarı verir - MocErrorDialogV2 'da modal olarak açar
   */
  WARNFE,
  /**
   * Ntn metodlar için
   */
  UNDEFINED,
  /**
   *
   */
  ACTION,
  /**
   * İşlem Aşamaları Hakkında Bilgi Verir
   */
   STEP,
  /**
   * Development - Arka Plan için Mesajlar (Debug türü)
   */
  DEV,
  INFOIMP,
  FAIL,
  WARNIMP,
  /**
   * Debug - Hata Ayıklama Amaçlı Mesajlar
   */
  DEBUG
}


/*
    const EMERGENCY = 'emergency';
    const ALERT     = 'alert';
    const CRITICAL  = 'critical';
    const ERROR     = 'error';
    const WARNING   = 'warning';
    const NOTICE    = 'notice';
    const INFO      = 'info';
    const DEBUG     = 'debug';
*/